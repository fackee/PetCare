package zjx.freelancer.petcare.service.monitor;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 海康威视摄像头监测器实现
 * 处理海康威视摄像头的监控数据
 */
@ApplicationScoped
public class HikvisionCameraMonitor implements SurveillanceMonitor {
    
    private static final Logger LOG = Logger.getLogger(HikvisionCameraMonitor.class);
    private static final String MONITOR_TYPE = "HIKVISION_CAMERA";
    
    @Override
    public String getMonitorType() {
        return MONITOR_TYPE;
    }
    
    @Override
    public MonitorResult processSurveillanceData(String deviceId, Object data) {
        try {
            if (!(data instanceof Map)) {
                return new MonitorResult(deviceId, "Invalid data type for Hikvision camera monitor");
            }
            
            Map<?, ?> dataMap = (Map<?, ?>) data;
            String eventType = (String) dataMap.get("eventType");
            
            if (eventType == null) {
                return new MonitorResult(deviceId, "Missing event type in Hikvision data");
            }
            
            // 处理不同类型的事件
            switch (eventType) {
                case "motion":
                    return processMotionEvent(deviceId, dataMap);
                case "alarm":
                    return processAlarmEvent(deviceId, dataMap);
                case "capture":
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
     * 处理运动检测事件
     */
    private MonitorResult processMotionEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = (String) dataMap.get("imageUrl");
        Long timestamp = (Long) dataMap.get("timestamp");
        LocalDateTime dateTime = timestamp != null ? 
            LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), java.time.ZoneId.systemDefault()) :
            LocalDateTime.now();
        
        return new MonitorResult(deviceId, imageUrl, dateTime, "motion", dataMap);
    }
    
    /**
     * 处理告警事件
     */
    private MonitorResult processAlarmEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = (String) dataMap.get("imageUrl");
        Long timestamp = (Long) dataMap.get("timestamp");
        LocalDateTime dateTime = timestamp != null ? 
            LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), java.time.ZoneId.systemDefault()) :
            LocalDateTime.now();
        
        return new MonitorResult(deviceId, imageUrl, dateTime, "alarm", dataMap);
    }
    
    /**
     * 处理抓拍事件
     */
    private MonitorResult processCaptureEvent(String deviceId, Map<?, ?> dataMap) {
        String imageUrl = (String) dataMap.get("imageUrl");
        Long timestamp = (Long) dataMap.get("timestamp");
        LocalDateTime dateTime = timestamp != null ? 
            LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), java.time.ZoneId.systemDefault()) :
            LocalDateTime.now();
        
        return new MonitorResult(deviceId, imageUrl, dateTime, "capture", dataMap);
    }
    
    @Override
    public boolean isDeviceOnline(String deviceId) {
        // 这里应该调用海康威视API检查设备在线状态
        // 暂时返回true，实际实现需要调用海康威视开放平台API
        LOG.infof("Checking Hikvision camera device online status: %s", deviceId);
        return true;
    }
    
    @Override
    public String getDeviceStatus(String deviceId) {
        // 这里应该调用海康威视API获取设备状态
        // 暂时返回ONLINE，实际实现需要调用海康威视开放平台API
        LOG.infof("Getting Hikvision camera device status: %s", deviceId);
        return "ONLINE";
    }
}
