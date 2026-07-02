package zjx.freelancer.petcare.service.monitor;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 通用摄像头监测器实现
 * 处理通用摄像头的监控数据
 */
@ApplicationScoped
public class GenericCameraMonitor implements SurveillanceMonitor {
    
    private static final Logger LOG = Logger.getLogger(GenericCameraMonitor.class);
    private static final String MONITOR_TYPE = "GENERIC_CAMERA";
    
    @Override
    public String getMonitorType() {
        return MONITOR_TYPE;
    }
    
    @Override
    public MonitorResult processSurveillanceData(String deviceId, Object data) {
        try {
            if (!(data instanceof Map)) {
                return new MonitorResult(deviceId, "Invalid data type for generic camera monitor");
            }
            
            Map<?, ?> dataMap = (Map<?, ?>) data;
            String eventType = (String) dataMap.get("eventType");
            
            if (eventType == null) {
                // 如果没有事件类型，尝试从其他字段推断
                eventType = inferEventType(dataMap);
            }
            
            // 处理不同类型的事件
            switch (eventType) {
                case "motion":
                case "detection":
                    return processDetectionEvent(deviceId, dataMap);
                case "alarm":
                case "alert":
                    return processAlarmEvent(deviceId, dataMap);
                case "capture":
                case "snapshot":
                    return processCaptureEvent(deviceId, dataMap);
                default:
                    LOG.warnf("Unknown event type: %s for device: %s", eventType, deviceId);
                    return new MonitorResult(deviceId, "Unknown event type: " + eventType);
            }
            
        } catch (Exception e) {
            LOG.errorf("Error processing surveillance data for device %s: %s", deviceId, e.getMessage(), e);
            return new MonitorResult(deviceId, "Error processing data: " + e.getMessage());
        }
    }
    
    /**
     * 推断事件类型
     */
    private String inferEventType(Map<?, ?> dataMap) {
        // 根据数据内容推断事件类型
        if (dataMap.containsKey("motionDetected") || dataMap.containsKey("motion")) {
            return "motion";
        } else if (dataMap.containsKey("alarm") || dataMap.containsKey("alert")) {
            return "alarm";
        } else if (dataMap.containsKey("capture") || dataMap.containsKey("snapshot")) {
            return "capture";
        }
        return "unknown";
    }
    
    /**
     * 处理检测事件
     */
    private MonitorResult processDetectionEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = extractImageUrl(dataMap);
        LocalDateTime timestamp = extractTimestamp(dataMap);
        
        return new MonitorResult(deviceId, imageUrl, timestamp, "detection", dataMap);
    }
    
    /**
     * 处理告警事件
     */
    private MonitorResult processAlarmEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = extractImageUrl(dataMap);
        LocalDateTime timestamp = extractTimestamp(dataMap);
        
        return new MonitorResult(deviceId, imageUrl, timestamp, "alarm", dataMap);
    }
    
    /**
     * 处理抓拍事件
     */
    private MonitorResult processCaptureEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = extractImageUrl(dataMap);
        LocalDateTime timestamp = extractTimestamp(dataMap);
        
        return new MonitorResult(deviceId, imageUrl, timestamp, "capture", dataMap);
    }
    
    /**
     * 提取图片URL
     */
    private String extractImageUrl(Map<?, ?> dataMap) {
        // 尝试多种可能的字段名
        String[] possibleFields = {"imageUrl", "image_url", "picUrl", "pic_url", "snapshotUrl", "snapshot_url"};
        
        for (String field : possibleFields) {
            Object value = dataMap.get(field);
            if (value instanceof String && !((String) value).isEmpty()) {
                return (String) value;
            }
        }
        
        return null;
    }
    
    /**
     * 提取时间戳
     */
    private LocalDateTime extractTimestamp(Map<?, ?> dataMap) {
        // 尝试多种可能的时间戳字段
        String[] possibleFields = {"timestamp", "time", "eventTime", "event_time", "createTime", "create_time"};
        
        for (String field : possibleFields) {
            Object value = dataMap.get(field);
            if (value instanceof Long) {
                return LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli((Long) value),
                    java.time.ZoneId.systemDefault()
                );
            } else if (value instanceof String) {
                try {
                    Long timestamp = Long.parseLong((String) value);
                    return LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(timestamp),
                        java.time.ZoneId.systemDefault()
                    );
                } catch (NumberFormatException e) {
                    // 忽略解析错误，继续尝试其他字段
                }
            }
        }
        
        return LocalDateTime.now();
    }
    
    @Override
    public boolean isDeviceOnline(String deviceId) {
        // 通用摄像头在线状态检查
        // 这里可以实现通用的设备状态检查逻辑
        LOG.infof("Checking generic camera device online status: %s", deviceId);
        return true;
    }
    
    @Override
    public String getDeviceStatus(String deviceId) {
        // 通用摄像头状态获取
        // 这里可以实现通用的设备状态获取逻辑
        LOG.infof("Getting generic camera device status: %s", deviceId);
        return "ONLINE";
    }
}
