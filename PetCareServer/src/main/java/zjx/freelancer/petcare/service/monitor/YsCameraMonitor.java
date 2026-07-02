package zjx.freelancer.petcare.service.monitor;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import zjx.freelancer.petcare.dto.WebhookMessage;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

/**
 * 萤石摄像头监测器实现
 * 处理萤石摄像头的监控数据
 */
@ApplicationScoped
public class YsCameraMonitor implements SurveillanceMonitor {
    
    private static final Logger LOG = Logger.getLogger(YsCameraMonitor.class);
    private static final String MONITOR_TYPE = "YS_CAMERA";
    
    @Inject
    Logger logger;
    
    @Override
    public String getMonitorType() {
        return MONITOR_TYPE;
    }
    
    @Override
    public MonitorResult processSurveillanceData(String deviceId, Object data) {
        try {
            if (!(data instanceof WebhookMessage)) {
                return new MonitorResult(deviceId, "Invalid data type for YS camera monitor");
            }
            
            WebhookMessage webhookMessage = (WebhookMessage) data;
            WebhookMessage.WebhookMessageHeader header = webhookMessage.getHeader();
            
            if (header == null) {
                return new MonitorResult(deviceId, "Missing webhook header");
            }
            
            // 处理不同类型的消息
            String messageType = header.getType();
            switch (messageType) {
                case "alarm":
                    return processAlarmMessage(deviceId, webhookMessage);
                case "capture":
                    return processCaptureMessage(deviceId, webhookMessage);
                case "record":
                    return processRecordMessage(deviceId, webhookMessage);
                default:
                    LOG.warnf("Unknown message type: %s for device: %s", messageType, deviceId);
                    return new MonitorResult(deviceId, "Unknown message type: " + messageType);
            }
            
        } catch (Exception e) {
            LOG.errorf("Error processing surveillance data for device %s: %s", deviceId, e.getMessage(), e);
            return new MonitorResult(deviceId, "Error processing data: " + e.getMessage());
        }
    }
    
    /**
     * 处理告警消息
     */
    private MonitorResult processAlarmMessage(String deviceId, WebhookMessage webhookMessage) {
        WebhookMessage.WebhookMessageHeader header = webhookMessage.getHeader();
        Object body = webhookMessage.getBody();
        
        // 从告警消息中提取图片URL
        String imageUrl = extractImageUrlFromAlarm(body);
        LocalDateTime timestamp = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(header.getMessageTime()),
            ZoneId.systemDefault()
        );
        
        return new MonitorResult(deviceId, imageUrl, timestamp, "alarm", body);
    }
    
    /**
     * 处理抓拍消息
     */
    private MonitorResult processCaptureMessage(String deviceId, WebhookMessage webhookMessage) {
        WebhookMessage.WebhookMessageHeader header = webhookMessage.getHeader();
        Object body = webhookMessage.getBody();
        
        // 从抓拍消息中提取图片URL
        String imageUrl = extractImageUrlFromCapture(body);
        LocalDateTime timestamp = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(header.getMessageTime()),
            ZoneId.systemDefault()
        );
        
        return new MonitorResult(deviceId, imageUrl, timestamp, "capture", body);
    }
    
    /**
     * 处理录像消息
     */
    private MonitorResult processRecordMessage(String deviceId, WebhookMessage webhookMessage) {
        WebhookMessage.WebhookMessageHeader header = webhookMessage.getHeader();
        Object body = webhookMessage.getBody();
        
        // 从录像消息中提取视频URL
        String videoUrl = extractVideoUrlFromRecord(body);
        LocalDateTime timestamp = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(header.getMessageTime()),
            ZoneId.systemDefault()
        );
        
        return new MonitorResult(deviceId, videoUrl, timestamp, "record", body);
    }
    
    /**
     * 从告警消息中提取图片URL
     */
    private String extractImageUrlFromAlarm(Object body) {
        if (body instanceof Map) {
            Map<?, ?> bodyMap = (Map<?, ?>) body;
            Object data = bodyMap.get("data");
            if (data instanceof Map) {
                Map<?, ?> dataMap = (Map<?, ?>) data;
                return (String) dataMap.get("picUrl");
            }
        }
        return null;
    }
    
    /**
     * 从抓拍消息中提取图片URL
     */
    private String extractImageUrlFromCapture(Object body) {
        if (body instanceof Map) {
            Map<?, ?> bodyMap = (Map<?, ?>) body;
            Object data = bodyMap.get("data");
            if (data instanceof Map) {
                Map<?, ?> dataMap = (Map<?, ?>) data;
                return (String) dataMap.get("picUrl");
            }
        }
        return null;
    }
    
    /**
     * 从录像消息中提取视频URL
     */
    private String extractVideoUrlFromRecord(Object body) {
        if (body instanceof Map) {
            Map<?, ?> bodyMap = (Map<?, ?>) body;
            Object data = bodyMap.get("data");
            if (data instanceof Map) {
                Map<?, ?> dataMap = (Map<?, ?>) data;
                return (String) dataMap.get("videoUrl");
            }
        }
        return null;
    }
    
    @Override
    public boolean isDeviceOnline(String deviceId) {
        // 这里应该调用萤石API检查设备在线状态
        // 暂时返回true，实际实现需要调用萤石开放平台API
        LOG.infof("Checking YS camera device online status: %s", deviceId);
        return true;
    }
    
    @Override
    public String getDeviceStatus(String deviceId) {
        // 这里应该调用萤石API获取设备状态
        // 暂时返回ONLINE，实际实现需要调用萤石开放平台API
        LOG.infof("Getting YS camera device status: %s", deviceId);
        return "ONLINE";
    }
}
