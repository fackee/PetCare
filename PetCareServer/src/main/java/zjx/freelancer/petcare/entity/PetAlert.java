package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宠物告警提醒实体类
 * 基于行为分析结果生成的告警提醒
 */
@Entity
@Table(name = "pet_alert", indexes = {
    @Index(name = "idx_pet_alert_user_identity_pet_id_alert_time", 
           columnList = "user_identity, pet_id, alert_time"),
    @Index(name = "idx_pet_alert_user_identity_pet_id_behavior_log_id", 
           columnList = "user_identity, pet_id, behavior_log_id")
})
@DynamicUpdate
@DynamicInsert
public class PetAlert extends PanacheEntity {

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;

    /**
     * 关联的宠物ID
     */
    @Column(name = "pet_id")
    public Long petId;

    /**
     * 关联的行为分析日志ID
     */
    @Column(name = "behavior_log_id")
    public Long behaviorLogId;

    /**
     * 告警类型：HEALTH(健康告警)、BEHAVIOR(行为异常)、SAFETY(安全告警)、
     * ENVIRONMENT(环境告警)、FEEDING(喂食提醒)、ACTIVITY(活动提醒)
     */
    @NotBlank(message = "告警类型不能为空")
    @Column(name = "alert_type", nullable = false)
    public String alertType;

    /**
     * 告警级别：LOW(低)、MEDIUM(中)、HIGH(高)、CRITICAL(严重)
     */
    @NotBlank(message = "告警级别不能为空")
    @Column(name = "alert_level", nullable = false)
    public String alertLevel;

    /**
     * 告警标题
     */
    @NotBlank(message = "告警标题不能为空")
    @Column(name = "alert_title", nullable = false)
    public String alertTitle;

    /**
     * 告警消息内容
     */
    @Column(name = "alert_message", columnDefinition = "TEXT")
    public String alertMessage;

    /**
     * 关联的图片URL
     */
    @Column(name = "image_url", length = 1024)
    public String imageUrl;

    /**
     * 告警时间
     */
    @NotNull(message = "告警时间不能为空")
    @Column(name = "alert_time", nullable = false)
    public LocalDateTime alertTime;

    /**
     * 是否已读
     */
    @Column(name = "is_read")
    public Boolean isRead;

    /**
     * 已读时间
     */
    @Column(name = "read_time")
    public LocalDateTime readTime;

    /**
     * 是否已删除
     */
    @Column(name = "is_deleted")
    public Boolean isDeleted;

    /**
     * 创建时间
     */
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;

    /**
     * 修改时间
     */
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;

    // ============== 枚举定义 ==============

    /**
     * 告警类型枚举
     */
    public enum AlertType {
        HEALTH("HEALTH", "健康告警", "发现宠物可能存在健康问题"),
        BEHAVIOR("BEHAVIOR", "行为异常", "检测到宠物异常行为"),
        SAFETY("SAFETY", "安全告警", "发现安全隐患或威胁"),
        ENVIRONMENT("ENVIRONMENT", "环境告警", "环境条件异常"),
        FEEDING("FEEDING", "喂食提醒", "喂食相关提醒"),
        ACTIVITY("ACTIVITY", "活动提醒", "宠物活动相关提醒"),
        ABSENCE("ABSENCE", "离开提醒", "宠物离开监控区域"),
        LONG_SLEEP("LONG_SLEEP", "长时睡眠", "宠物长时间未活动"),
        STRANGER("STRANGER", "陌生人提醒", "检测到陌生人");

        private final String code;
        private final String name;
        private final String description;

        AlertType(String code, String name, String description) {
            this.code = code;
            this.name = name;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public String getDescription() { return description; }

        public static AlertType fromCode(String code) {
            for (AlertType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Invalid alert type code: " + code);
        }
    }

    /**
     * 告警级别枚举
     */
    public enum AlertLevel {
        LOW("LOW", "低", "一般提醒，无需紧急处理"),
        MEDIUM("MEDIUM", "中", "需要关注，建议及时查看"),
        HIGH("HIGH", "高", "重要告警，需要尽快处理"),
        CRITICAL("CRITICAL", "严重", "紧急告警，需要立即处理");

        private final String code;
        private final String name;
        private final String description;

        AlertLevel(String code, String name, String description) {
            this.code = code;
            this.name = name;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public String getDescription() { return description; }

        public static AlertLevel fromCode(String code) {
            for (AlertLevel level : values()) {
                if (level.code.equals(code)) {
                    return level;
                }
            }
            return LOW;
        }
    }

    // ============== 查询方法 ==============

    /**
     * 根据用户ID查找告警
     */
    public static List<PetAlert> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false order by alertTime desc", userIdentity).list();
    }

    /**
     * 根据宠物ID查找告警
     */
    public static List<PetAlert> findByPetId(Long petId) {
        return find("petId = ?1 and isDeleted = false order by alertTime desc", petId).list();
    }

    /**
     * 查找用户未读告警
     */
    public static List<PetAlert> findUnreadByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isRead = false and isDeleted = false order by alertTime desc", userIdentity).list();
    }

    /**
     * 统计用户未读告警数量
     */
    public static long countUnreadByUserIdentity(String userIdentity) {
        return count("userIdentity = ?1 and isRead = false and isDeleted = false", userIdentity);
    }

    /**
     * 根据告警类型查找
     */
    public static List<PetAlert> findByAlertType(String userIdentity, String alertType) {
        return find("userIdentity = ?1 and alertType = ?2 and isDeleted = false order by alertTime desc", 
                userIdentity, alertType).list();
    }

    /**
     * 根据告警级别查找
     */
    public static List<PetAlert> findByAlertLevel(String userIdentity, String alertLevel) {
        return find("userIdentity = ?1 and alertLevel = ?2 and isDeleted = false order by alertTime desc", 
                userIdentity, alertLevel).list();
    }

    /**
     * 查找高级别告警（HIGH 和 CRITICAL）
     */
    public static List<PetAlert> findHighLevelAlerts(String userIdentity) {
        return find("userIdentity = ?1 and (alertLevel = 'HIGH' or alertLevel = 'CRITICAL') and isDeleted = false order by alertTime desc", 
                userIdentity).list();
    }

    /**
     * 根据行为日志ID查找告警
     */
    public static List<PetAlert> findByBehaviorLogId(Long behaviorLogId) {
        return find("behaviorLogId = ?1 and isDeleted = false", behaviorLogId).list();
    }

    /**
     * 查找时间范围内的告警
     */
    public static List<PetAlert> findByTimeRange(String userIdentity, LocalDateTime startTime, LocalDateTime endTime) {
        return find("userIdentity = ?1 and alertTime >= ?2 and alertTime <= ?3 and isDeleted = false order by alertTime desc",
                userIdentity, startTime, endTime).list();
    }

    /**
     * 标记所有告警为已读
     */
    public static int markAllAsRead(String userIdentity) {
        return update("isRead = true, readTime = ?1, gmtModified = ?1 where userIdentity = ?2 and isRead = false and isDeleted = false",
                LocalDateTime.now(), userIdentity);
    }
}
