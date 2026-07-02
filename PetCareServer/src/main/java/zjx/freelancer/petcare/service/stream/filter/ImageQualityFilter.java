package zjx.freelancer.petcare.service.stream.filter;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.service.stream.FrameFilter;
import zjx.freelancer.petcare.service.stream.FrameAnalysisContext;

import java.awt.image.BufferedImage;

/**
 * 图像质量过滤器
 * 检查图像质量是否满足分析要求（分辨率、亮度等）
 * 优先级：10（高优先级，先执行）
 */
@ApplicationScoped
@Slf4j
public class ImageQualityFilter implements FrameFilter {
    
    private static final int MIN_WIDTH = 320;
    private static final int MIN_HEIGHT = 240;
    private static final double MIN_BRIGHTNESS = 0.1; // 最小亮度阈值
    
    @Override
    public String getName() {
        return "ImageQualityFilter";
    }
    
    @Override
    public int getPriority() {
        return 10;
    }
    
    @Override
    public boolean filter(FrameAnalysisContext context) {
        BufferedImage frame = context.getFrame();
        
        if (frame == null) {
            log.debug("Frame is null, rejecting");
            return false;
        }
        
        // 检查分辨率
        int width = frame.getWidth();
        int height = frame.getHeight();
        
        if (width < MIN_WIDTH || height < MIN_HEIGHT) {
            log.debug("Frame resolution too low: {}x{} (min: {}x{})", 
                width, height, MIN_WIDTH, MIN_HEIGHT);
            return false;
        }
        
        // 检查亮度（简单实现）
        double brightness = calculateAverageBrightness(frame);
        if (brightness < MIN_BRIGHTNESS) {
            log.debug("Frame too dark: {} (min: {})", brightness, MIN_BRIGHTNESS);
            return false;
        }
        
        // 将亮度信息存储到上下文中，供后续过滤器使用
        context.setAttribute("brightness", brightness);
        context.setAttribute("width", width);
        context.setAttribute("height", height);
        
        return true;
    }
    
    /**
     * 计算图像的平均亮度
     */
    private double calculateAverageBrightness(BufferedImage image) {
        long sum = 0;
        int count = 0;
        
        // 采样计算，避免处理所有像素
        int step = Math.max(1, Math.min(image.getWidth(), image.getHeight()) / 50);
        
        for (int x = 0; x < image.getWidth(); x += step) {
            for (int y = 0; y < image.getHeight(); y += step) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // 使用相对亮度公式
                double brightness = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                sum += brightness;
                count++;
            }
        }
        
        return count > 0 ? (double) sum / count : 0.0;
    }
}

