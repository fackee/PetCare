package zjx.freelancer.petcare.service.stream;

import lombok.Data;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 帧分析上下文
 * 包含当前帧的信息和分析过程中的数据
 */
@Data
public class FrameAnalysisContext {
    
    /**
     * 设备序列号
     */
    private String deviceSerial;
    
    /**
     * 流ID
     */
    private Long streamId;
    
    /**
     * RTMP流地址
     */
    private String rtmpStreamUrl;
    
    /**
     * 当前帧图像
     */
    private BufferedImage frame;
    
    /**
     * 帧序号
     */
    private Long frameNumber;
    
    /**
     * 帧时间戳
     */
    private LocalDateTime timestamp;
    
    /**
     * 是否通过所有过滤器
     */
    private boolean passed = true;
    
    /**
     * 被拒绝的过滤器名称
     */
    private String rejectedBy;
    
    /**
     * 拒绝原因
     */
    private String rejectionReason;
    
    /**
     * 扩展属性，用于在过滤链中传递数据
     */
    private Map<String, Object> attributes = new HashMap<>();
    
    /**
     * 添加属性
     */
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
    
    /**
     * 获取属性
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key) {
        return (T) attributes.get(key);
    }
    
    /**
     * 标记为未通过
     */
    public void reject(String filterName, String reason) {
        this.passed = false;
        this.rejectedBy = filterName;
        this.rejectionReason = reason;
    }
}

