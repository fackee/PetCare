package zjx.freelancer.petcare.service.monitor;

import java.time.LocalDateTime;

/**
 * 监控数据监测器接口
 * 使用策略模式支持不同设备类型的监控数据处理
 */
public interface SurveillanceMonitor {
    
    /**
     * 获取监测器类型
     * @return 监测器类型
     */
    String getMonitorType();
    
    /**
     * 处理监控数据
     * @param deviceId 设备ID
     * @param data 监控数据
     * @return 处理结果
     */
    MonitorResult processSurveillanceData(String deviceId, Object data);
    
    /**
     * 检查设备是否在线
     * @param deviceId 设备ID
     * @return 是否在线
     */
    boolean isDeviceOnline(String deviceId);
    
    /**
     * 获取设备状态
     * @param deviceId 设备ID
     * @return 设备状态
     */
    String getDeviceStatus(String deviceId);
    
    /**
     * 监控结果数据类
     */
    class MonitorResult {
        private String deviceId;
        private String imageUrl;
        private LocalDateTime timestamp;
        private String dataType;
        private Object rawData;
        private boolean success;
        private String errorMessage;
        
        public MonitorResult() {}
        
        public MonitorResult(String deviceId, String imageUrl, LocalDateTime timestamp, String dataType, Object rawData) {
            this.deviceId = deviceId;
            this.imageUrl = imageUrl;
            this.timestamp = timestamp;
            this.dataType = dataType;
            this.rawData = rawData;
            this.success = true;
        }
        
        public MonitorResult(String deviceId, String errorMessage) {
            this.deviceId = deviceId;
            this.errorMessage = errorMessage;
            this.success = false;
        }
        
        // Getters and Setters
        public String getDeviceId() {
            return deviceId;
        }
        
        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }
        
        public String getImageUrl() {
            return imageUrl;
        }
        
        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
        
        public LocalDateTime getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
        
        public String getDataType() {
            return dataType;
        }
        
        public void setDataType(String dataType) {
            this.dataType = dataType;
        }
        
        public Object getRawData() {
            return rawData;
        }
        
        public void setRawData(Object rawData) {
            this.rawData = rawData;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
