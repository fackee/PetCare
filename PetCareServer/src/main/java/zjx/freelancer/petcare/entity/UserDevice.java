package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

/**
 * 用户设备授权实体类
 * 存储用户授权的监控设备信息
 */
@Entity
@Table(name = "user_devices")
@DynamicUpdate
@DynamicInsert
public class UserDevice extends PanacheEntity {
    
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;
    
    @NotBlank(message = "设备ID不能为空")
    @Column(name = "device_id", nullable = false)
    public String deviceId;
    
    @NotBlank(message = "设备名称不能为空")
    @Column(name = "device_name")
    public String deviceName;
    
    @NotBlank(message = "设备类型不能为空")
    @Column(name = "device_type", nullable = false)
    public String deviceType;
    
    @Column(name = "device_status")
    public String deviceStatus;
    
    @Column(name = "authorization_time")
    public LocalDateTime authorizationTime;
    
    @Column(name = "last_activity_time")
    public LocalDateTime lastActivityTime;
    
    @Column(name = "is_active")
    public Boolean isActive;
    
    @Column(name = "is_deleted")
    public Boolean isDeleted;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    // 设备类型枚举
    public enum DeviceType {
        YS_CAMERA("YS_CAMERA", "萤石摄像头"),
        HIKVISION_CAMERA("HIKVISION_CAMERA", "海康威视摄像头"),
        DAHUA_CAMERA("DAHUA_CAMERA", "大华摄像头"),
        GENERIC_CAMERA("GENERIC_CAMERA", "通用摄像头");
        
        private final String code;
        private final String description;
        
        DeviceType(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static DeviceType fromCode(String code) {
            for (DeviceType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Invalid device type code: " + code);
        }
    }
    
    // 设备状态枚举
    public enum DeviceStatus {
        ONLINE("ONLINE", "在线"),
        OFFLINE("OFFLINE", "离线"),
        ERROR("ERROR", "错误"),
        MAINTENANCE("MAINTENANCE", "维护中");
        
        private final String code;
        private final String description;
        
        DeviceStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static DeviceStatus fromCode(String code) {
            for (DeviceStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Invalid device status code: " + code);
        }
    }
    
    // 根据用户ID查找设备
    public static java.util.List<UserDevice> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false", userIdentity).list();
    }
    
    // 根据设备ID查找设备
    public static UserDevice findByDeviceId(String deviceId) {
        return find("deviceId = ?1 and isDeleted = false", deviceId).firstResult();
    }
    
    // 根据用户ID和设备ID查找设备
    public static UserDevice findByUserIdentityAndDeviceId(String userIdentity, String deviceId) {
        return find("userIdentity = ?1 and deviceId = ?2 and isDeleted = false", userIdentity, deviceId).firstResult();
    }
}
