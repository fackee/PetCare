package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

/**
 * 监控分析结果实体类
 * 存储AI分析监控图片的结果
 */
@Entity
@Table(name = "surveillance_analysis")
@DynamicUpdate
@DynamicInsert
public class SurveillanceAnalysis extends PanacheEntity {
    
    @NotBlank(message = "设备ID不能为空")
    @Column(name = "device_id", nullable = false)
    public String deviceId;
    
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;
    
    @Column(name = "image_url")
    public String imageUrl;
    
    @Column(name = "image_timestamp")
    public LocalDateTime imageTimestamp;
    
    @Column(name = "analysis_type")
    public String analysisType;
    
    @Column(name = "analysis_result", columnDefinition = "TEXT")
    public String analysisResult;
    
    @Column(name = "confidence_score")
    public Double confidenceScore;
    
    @Column(name = "detected_objects", columnDefinition = "TEXT")
    public String detectedObjects;
    
    @Column(name = "alert_level")
    public String alertLevel;
    
    @Column(name = "is_processed")
    public Boolean isProcessed;
    
    @Column(name = "is_deleted")
    public Boolean isDeleted;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    // 分析类型枚举
    public enum AnalysisType {
        PET_BEHAVIOR("PET_BEHAVIOR", "宠物行为分析"),
        PET_HEALTH("PET_HEALTH", "宠物健康监测"),
        ENVIRONMENT("ENVIRONMENT", "环境监测"),
        SECURITY("SECURITY", "安全监测"),
        GENERAL("GENERAL", "通用分析");
        
        private final String code;
        private final String description;
        
        AnalysisType(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static AnalysisType fromCode(String code) {
            for (AnalysisType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Invalid analysis type code: " + code);
        }
    }
    
    // 告警级别枚举
    public enum AlertLevel {
        LOW("LOW", "低"),
        MEDIUM("MEDIUM", "中"),
        HIGH("HIGH", "高"),
        CRITICAL("CRITICAL", "严重");
        
        private final String code;
        private final String description;
        
        AlertLevel(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static AlertLevel fromCode(String code) {
            for (AlertLevel level : values()) {
                if (level.code.equals(code)) {
                    return level;
                }
            }
            throw new IllegalArgumentException("Invalid alert level code: " + code);
        }
    }
    
    // 根据设备ID查找分析结果
    public static java.util.List<SurveillanceAnalysis> findByDeviceId(String deviceId) {
        return find("deviceId = ?1 and isDeleted = false", deviceId).list();
    }
    
    // 根据用户ID查找分析结果
    public static java.util.List<SurveillanceAnalysis> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false", userIdentity).list();
    }
    
    // 根据告警级别查找分析结果
    public static java.util.List<SurveillanceAnalysis> findByAlertLevel(String alertLevel) {
        return find("alertLevel = ?1 and isDeleted = false", alertLevel).list();
    }
}
