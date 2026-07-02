package zjx.freelancer.petcare.service.stream.filter;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.service.stream.FrameFilter;
import zjx.freelancer.petcare.service.stream.FrameAnalysisContext;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 运动检测过滤器
 * 检测画面中是否有运动，只有检测到运动时才通过
 * 优先级：20（在图像质量检查之后）
 */
@ApplicationScoped
@Slf4j
public class MotionDetectionFilter implements FrameFilter {
    
    /**
     * 存储每个流的前一帧，用于运动检测
     */
    private final Map<Long, BufferedImage> previousFrames = new ConcurrentHashMap<>();
    
    private static final double MOTION_THRESHOLD = 0.05; // 运动阈值（5%的像素变化）
    private static final int SAMPLE_STEP = 10; // 采样步长，用于性能优化
    
    @Override
    public String getName() {
        return "MotionDetectionFilter";
    }
    
    @Override
    public int getPriority() {
        return 20;
    }
    
    @Override
    public boolean filter(FrameAnalysisContext context) {
        BufferedImage currentFrame = context.getFrame();
        Long streamId = context.getStreamId();
        
        if (currentFrame == null) {
            return false;
        }
        
        BufferedImage previousFrame = previousFrames.get(streamId);
        
        // 如果是第一帧，直接通过并保存
        if (previousFrame == null) {
            previousFrames.put(streamId, deepCopy(currentFrame));
            context.setAttribute("motionDetected", false);
            return true;
        }
        
        // 计算运动量
        double motionRatio = calculateMotionRatio(previousFrame, currentFrame);
        
        // 更新前一帧
        previousFrames.put(streamId, deepCopy(currentFrame));
        
        // 将运动信息存储到上下文中
        context.setAttribute("motionRatio", motionRatio);
        context.setAttribute("motionDetected", motionRatio > MOTION_THRESHOLD);
        
        // 只有检测到运动时才通过
        if (motionRatio > MOTION_THRESHOLD) {
            log.debug("Motion detected: {} (threshold: {})", motionRatio, MOTION_THRESHOLD);
            return true;
        } else {
            log.debug("No significant motion detected: {} (threshold: {})", 
                motionRatio, MOTION_THRESHOLD);
            return false;
        }
    }
    
    /**
     * 计算两帧之间的运动比例
     */
    private double calculateMotionRatio(BufferedImage frame1, BufferedImage frame2) {
        if (frame1.getWidth() != frame2.getWidth() || 
            frame1.getHeight() != frame2.getHeight()) {
            // 尺寸不匹配，认为有运动
            return 1.0;
        }
        
        int changedPixels = 0;
        int totalPixels = 0;
        
        // 采样计算，提高性能
        for (int x = 0; x < frame1.getWidth(); x += SAMPLE_STEP) {
            for (int y = 0; y < frame1.getHeight(); y += SAMPLE_STEP) {
                int rgb1 = frame1.getRGB(x, y);
                int rgb2 = frame2.getRGB(x, y);
                
                // 计算像素差异
                int diff = Math.abs(
                    ((rgb1 >> 16) & 0xFF) - ((rgb2 >> 16) & 0xFF)) +
                    Math.abs(((rgb1 >> 8) & 0xFF) - ((rgb2 >> 8) & 0xFF)) +
                    Math.abs((rgb1 & 0xFF) - (rgb2 & 0xFF));
                
                // 如果差异超过阈值，认为像素发生了变化
                if (diff > 30) { // 阈值可调整
                    changedPixels++;
                }
                totalPixels++;
            }
        }
        
        return totalPixels > 0 ? (double) changedPixels / totalPixels : 0.0;
    }
    
    /**
     * 深拷贝BufferedImage
     */
    private BufferedImage deepCopy(BufferedImage image) {
        BufferedImage copy = new BufferedImage(
            image.getWidth(),
            image.getHeight(),
            image.getType()
        );
        copy.getGraphics().drawImage(image, 0, 0, null);
        return copy;
    }
}

