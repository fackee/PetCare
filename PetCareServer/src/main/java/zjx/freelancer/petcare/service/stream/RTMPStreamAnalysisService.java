package zjx.freelancer.petcare.service.stream;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

import javax.imageio.ImageIO;

/**
 * RTMP流分析服务
 * 负责启动和管理RTMP流的帧分析任务
 */
@ApplicationScoped
@Slf4j
public class RTMPStreamAnalysisService {
    
    @Inject
    FrameAnalysisChain analysisChain;
    
    /**
     * 流分析任务管理器
     * key: streamId, value: 分析任务
     */
    private final ConcurrentHashMap<Long, StreamAnalysisTask> activeTasks = new ConcurrentHashMap<>();
    
    /**
     * 线程池，用于执行流分析任务
     */
    private final ExecutorService executorService = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "rtmp-stream-analysis-" + System.currentTimeMillis());
        t.setDaemon(true);
        return t;
    });
    
    /**
     * 启动RTMP流分析任务
     * @param deviceSerial 设备序列号
     * @param streamId 流ID
     * @param rtmpStreamUrl RTMP流地址
     */
    public void startStreamAnalysis(String deviceSerial, Long streamId, String rtmpStreamUrl) {
        if (activeTasks.containsKey(streamId)) {
            log.warn("Stream analysis already running for streamId: {}", streamId);
            return;
        }
        
        log.info("Starting RTMP stream analysis - deviceSerial: {}, streamId: {}, url: {}", 
            deviceSerial, streamId, rtmpStreamUrl);
        
        StreamAnalysisTask task = new StreamAnalysisTask(deviceSerial, streamId, rtmpStreamUrl);
        activeTasks.put(streamId, task);
        
        CompletableFuture.runAsync(task, executorService)
            .whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.error("Stream analysis task failed for streamId: {}", streamId, throwable);
                }
                activeTasks.remove(streamId);
                log.info("Stream analysis task completed for streamId: {}", streamId);
            });
    }
    
    /**
     * 停止RTMP流分析任务
     * @param streamId 流ID
     */
    public void stopStreamAnalysis(Long streamId) {
        StreamAnalysisTask task = activeTasks.remove(streamId);
        if (task != null) {
            task.stop();
            log.info("Stopped stream analysis for streamId: {}", streamId);
        } else {
            log.warn("No active stream analysis task found for streamId: {}", streamId);
        }
    }
    
    /**
     * 检查流分析任务是否正在运行
     * @param streamId 流ID
     * @return true表示正在运行
     */
    public boolean isAnalysisRunning(Long streamId) {
        return activeTasks.containsKey(streamId);
    }
    
    /**
     * 流分析任务
     */
    private class StreamAnalysisTask implements Runnable {
        private final String deviceSerial;
        private final Long streamId;
        private final String rtmpStreamUrl;
        private volatile boolean running = true;
        private final AtomicLong frameCounter = new AtomicLong(0);
        
        public StreamAnalysisTask(String deviceSerial, Long streamId, String rtmpStreamUrl) {
            this.deviceSerial = deviceSerial;
            this.streamId = streamId;
            this.rtmpStreamUrl = rtmpStreamUrl;
        }
        
        public void stop() {
            this.running = false;
        }
        
        @Override
        public void run() {
            log.info("Stream analysis task started - deviceSerial: {}, streamId: {}", 
                deviceSerial, streamId);
            
            Process process = null;
            try {
                // 检查FFmpeg是否可用
                if (!isFFmpegAvailable()) {
                    log.error("FFmpeg is not available in system PATH. Please install FFmpeg to enable stream analysis.");
                    return;
                }
                
                // 使用FFmpeg从RTMP流中提取帧
                // 注意：这里需要系统安装FFmpeg，或者使用Java视频处理库
                ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-i", rtmpStreamUrl,
                    "-vf", "fps=1",  // 每秒提取1帧
                    "-f", "image2pipe",
                    "-vcodec", "png",
                    "-pix_fmt", "rgb24",  // 使用RGB格式，提高兼容性
                    "-"
                );
                
                pb.redirectErrorStream(true);
                process = pb.start();
                
                try (InputStream inputStream = process.getInputStream()) {
                    while (running && process.isAlive()) {
                        // 从流中读取图像帧
                        // 注意：这是一个简化的实现，实际需要处理PNG流的解析
                        BufferedImage frame = readFrameFromStream(inputStream);
                        
                        if (frame != null) {
                            processFrame(frame);
                        } else {
                            // 如果读取失败，等待一段时间后重试
                            Thread.sleep(100);
                        }
                        
                        // 控制帧率，避免CPU过载
                        Thread.sleep(1000); // 每秒处理一帧
                    }
                }
                
            } catch (InterruptedException e) {
                log.info("Stream analysis task interrupted for streamId: {}", streamId);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("Error in stream analysis task for streamId: {}", streamId, e);
            } finally {
                if (process != null && process.isAlive()) {
                    process.destroy();
                    try {
                        // 等待进程结束，最多等待5秒
                        if (!process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) {
                            process.destroyForcibly();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        process.destroyForcibly();
                    }
                }
                log.info("Stream analysis task stopped - deviceSerial: {}, streamId: {}", 
                    deviceSerial, streamId);
            }
        }
        
        /**
         * 检查FFmpeg是否可用
         */
        private boolean isFFmpegAvailable() {
            try {
                ProcessBuilder pb = new ProcessBuilder("ffmpeg", "-version");
                pb.redirectErrorStream(true);
                Process process = pb.start();
                int exitCode = process.waitFor();
                return exitCode == 0;
            } catch (Exception e) {
                log.debug("FFmpeg check failed: {}", e.getMessage());
                return false;
            }
        }
        
        /**
         * 从输入流中读取一帧图像
         * 注意：这是一个简化的实现，实际需要更复杂的PNG流解析
         */
        private BufferedImage readFrameFromStream(InputStream inputStream) {
            try {
                // 实际实现中，需要处理PNG流的边界检测
                // 这里使用ImageIO作为示例，实际可能需要更复杂的解析逻辑
                return ImageIO.read(inputStream);
            } catch (Exception e) {
                log.debug("Failed to read frame from stream: {}", e.getMessage());
                return null;
            }
        }
        
        /**
         * 处理单帧图像
         */
        private void processFrame(BufferedImage frame) {
            long frameNumber = frameCounter.incrementAndGet();
            
            // 创建分析上下文
            FrameAnalysisContext context = new FrameAnalysisContext();
            context.setDeviceSerial(deviceSerial);
            context.setStreamId(streamId);
            context.setRtmpStreamUrl(rtmpStreamUrl);
            context.setFrame(frame);
            context.setFrameNumber(frameNumber);
            context.setTimestamp(LocalDateTime.now());
            
            // 执行过滤链分析
            boolean passed = analysisChain.process(context);
            
            if (passed) {
                log.debug("Frame {} passed all filters", frameNumber);
                // 可以在这里添加后续处理，比如保存帧、触发事件等
                onFramePassed(context);
            } else {
                log.debug("Frame {} rejected by filter: {} - {}", 
                    frameNumber, context.getRejectedBy(), context.getRejectionReason());
                // 可以在这里添加拒绝处理逻辑
                onFrameRejected(context);
            }
        }
        
        /**
         * 帧通过所有过滤器后的处理
         */
        private void onFramePassed(FrameAnalysisContext context) {
            // 可以在这里添加后续处理逻辑
            // 例如：保存帧到OSS、触发AI分析、发送通知等
        }
        
        /**
         * 帧被拒绝后的处理
         */
        private void onFrameRejected(FrameAnalysisContext context) {
            // 可以在这里添加拒绝处理逻辑
            // 例如：记录日志、统计信息等
        }
    }
}

