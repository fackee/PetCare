package zjx.freelancer.petcare.service.monitor;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import zjx.freelancer.petcare.entity.UserDevice;

import java.util.HashMap;
import java.util.Map;

/**
 * 监控监测器工厂类
 * 使用工厂模式根据设备类型创建相应的监测器
 */
@ApplicationScoped
public class SurveillanceMonitorFactory {
    
    private static final Logger LOG = Logger.getLogger(SurveillanceMonitorFactory.class);
    
    @Inject
    YsCameraMonitor ysCameraMonitor;
    
    @Inject
    HikvisionCameraMonitor hikvisionCameraMonitor;
    
    @Inject
    GenericCameraMonitor genericCameraMonitor;
    
    private final Map<String, SurveillanceMonitor> monitorMap = new HashMap<>();
    
    /**
     * 根据设备类型获取监测器
     * @param deviceType 设备类型
     * @return 监测器实例
     */
    public SurveillanceMonitor getMonitor(String deviceType) {
        if (monitorMap.isEmpty()) {
            initializeMonitorMap();
        }
        
        SurveillanceMonitor monitor = monitorMap.get(deviceType);
        if (monitor == null) {
            LOG.warnf("No monitor found for device type: %s, using generic monitor", deviceType);
            monitor = genericCameraMonitor;
        }
        
        return monitor;
    }
    
    /**
     * 根据设备实体获取监测器
     * @param device 设备实体
     * @return 监测器实例
     */
    public SurveillanceMonitor getMonitor(UserDevice device) {
        if (device == null || device.deviceType == null) {
            LOG.warn("Device or device type is null, using generic monitor");
            return genericCameraMonitor;
        }
        
        return getMonitor(device.deviceType);
    }
    
    @PostConstruct
    public void initializeMonitorMap() {
        monitorMap.put(UserDevice.DeviceType.YS_CAMERA.getCode(), ysCameraMonitor);
        monitorMap.put(UserDevice.DeviceType.HIKVISION_CAMERA.getCode(), hikvisionCameraMonitor);
        monitorMap.put(UserDevice.DeviceType.DAHUA_CAMERA.getCode(), genericCameraMonitor);
        monitorMap.put(UserDevice.DeviceType.GENERIC_CAMERA.getCode(), genericCameraMonitor);
        
        LOG.info("Surveillance monitor map initialized with " + monitorMap.size() + " monitors");
    }
    
    /**
     * 获取所有支持的设备类型
     * @return 支持的设备类型列表
     */
    public String[] getSupportedDeviceTypes() {
        return new String[]{
            UserDevice.DeviceType.YS_CAMERA.getCode(),
            UserDevice.DeviceType.HIKVISION_CAMERA.getCode(),
            UserDevice.DeviceType.DAHUA_CAMERA.getCode(),
            UserDevice.DeviceType.GENERIC_CAMERA.getCode()
        };
    }
    
    /**
     * 检查是否支持指定的设备类型
     * @param deviceType 设备类型
     * @return 是否支持
     */
    public boolean isSupportedDeviceType(String deviceType) {
        if (monitorMap.isEmpty()) {
            initializeMonitorMap();
        }
        
        return monitorMap.containsKey(deviceType);
    }
}
