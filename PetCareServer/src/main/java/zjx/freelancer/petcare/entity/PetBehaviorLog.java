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
 * 宠物行为分析日志实体类
 * 存储通过监控摄像头分析的宠物行为记录
 */
@Entity
@Table(name = "pet_behavior_log", indexes = {
    @Index(name = "idx_pet_behavior_user_identity_pet_id_device_serial_capture_time", 
           columnList = "user_identity, pet_id, device_serial, capture_time")
})
@DynamicUpdate
@DynamicInsert
public class PetBehaviorLog extends PanacheEntity {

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
     * 设备序列号
     */
    @Column(name = "device_serial")
    public String deviceSerial;

    /**
     * 设备名称
     */
    @Column(name = "device_name")
    public String deviceName;

    /**
     * 抓拍图片URL
     */
    @Column(name = "image_url", length = 1024)
    public String imageUrl;

    /**
     * 视频片段URL（如果有）
     */
    @Column(name = "video_url", length = 1024)
    public String videoUrl;

    /**
     * 抓拍时间
     */
    @NotNull(message = "抓拍时间不能为空")
    @Column(name = "capture_time", nullable = false)
    public LocalDateTime captureTime;

    /**
     * 行为类型：SLEEPING(睡觉)、PLAYING(玩耍)、EATING(进食)、DRINKING(喝水)、
     * RESTING(休息)、WALKING(走动)、RUNNING(奔跑)、GROOMING(梳理毛发)、OTHER(其他)
     */
    @Column(name = "behavior_type")
    public String behaviorType;

    /**
     * 宠物情绪状态：HAPPY(开心)、CALM(平静)、ANXIOUS(焦虑)、EXCITED(兴奋)、
     * TIRED(疲惫)、SCARED(害怕)、UNKNOWN(未知)
     */
    @Column(name = "emotion_state")
    public String emotionState;

    /**
     * AI分析结果（JSON格式的详细分析）
     */
    @Column(name = "analysis_result", columnDefinition = "TEXT")
    public String analysisResult;

    /**
     * 检测到的对象（JSON数组格式）
     */
    @Column(name = "detected_objects", columnDefinition = "TEXT")
    public String detectedObjects;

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
     * 行为类型枚举
     */
    public enum BehaviorType {
        SLEEPING("SLEEPING", "睡觉"),
        PLAYING("PLAYING", "玩耍"),
        EATING("EATING", "进食"),
        DRINKING("DRINKING", "喝水"),
        RESTING("RESTING", "休息"),
        WALKING("WALKING", "走动"),
        RUNNING("RUNNING", "奔跑"),
        GROOMING("GROOMING", "梳理毛发"),
        EXPLORING("EXPLORING", "探索"),
        HIDING("HIDING", "躲藏"),
        OTHER("OTHER", "其他");

        private final String code;
        private final String description;

        BehaviorType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static BehaviorType fromCode(String code) {
            for (BehaviorType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            return OTHER;
        }
    }

    /**
     * 情绪状态枚举
     */
    public enum EmotionState {
        HAPPY("HAPPY", "开心"),
        CALM("CALM", "平静"),
        ANXIOUS("ANXIOUS", "焦虑"),
        EXCITED("EXCITED", "兴奋"),
        TIRED("TIRED", "疲惫"),
        SCARED("SCARED", "害怕"),
        ANGRY("ANGRY", "生气"),
        UNKNOWN("UNKNOWN", "未知");

        private final String code;
        private final String description;

        EmotionState(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static EmotionState fromCode(String code) {
            for (EmotionState state : values()) {
                if (state.code.equals(code)) {
                    return state;
                }
            }
            return UNKNOWN;
        }
    }

    // ============== 查询方法 ==============

    /**
     * 根据宠物ID查找行为日志
     */
    public static List<PetBehaviorLog> findByPetId(Long petId) {
        return find("petId = ?1 and isDeleted = false order by captureTime desc", petId).list();
    }

    /**
     * 根据用户ID查找行为日志
     */
    public static List<PetBehaviorLog> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false order by captureTime desc", userIdentity).list();
    }

    /**
     * 根据设备序列号查找行为日志
     */
    public static List<PetBehaviorLog> findByDeviceSerial(String deviceSerial) {
        return find("deviceSerial = ?1 and isDeleted = false order by captureTime desc", deviceSerial).list();
    }

    /**
     * 根据宠物ID和时间范围查找行为日志
     */
    public static List<PetBehaviorLog> findByPetIdAndTimeRange(Long petId, LocalDateTime startTime, LocalDateTime endTime) {
        return find("petId = ?1 and captureTime >= ?2 and captureTime <= ?3 and isDeleted = false order by captureTime asc", 
                petId, startTime, endTime).list();
    }

    /**
     * 根据行为类型查找日志
     */
    public static List<PetBehaviorLog> findByBehaviorType(String behaviorType) {
        return find("behaviorType = ?1 and isDeleted = false order by captureTime desc", behaviorType).list();
    }

    /**
     * 获取宠物某天的所有行为日志
     */
    public static List<PetBehaviorLog> findByPetIdAndDate(Long petId, LocalDateTime dateStart, LocalDateTime dateEnd) {
        return find("petId = ?1 and captureTime >= ?2 and captureTime < ?3 and isDeleted = false order by captureTime asc",
                petId, dateStart, dateEnd).list();
    }

    /**
     * 根据用户ID和时间范围查找行为日志
     */
    public static List<PetBehaviorLog> findByUserIdentityAndTimeRange(String userIdentity, LocalDateTime startTime, LocalDateTime endTime) {
        return find("userIdentity = ?1 and captureTime >= ?2 and captureTime <= ?3 and isDeleted = false order by captureTime asc",
                userIdentity, startTime, endTime).list();
    }
}
