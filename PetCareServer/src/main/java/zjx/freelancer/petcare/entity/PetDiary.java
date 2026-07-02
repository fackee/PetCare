package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 宠物日记实体类
 * 通过分析宠物一整天的行为日志生成的日记
 */
@Entity
@Table(name = "pet_diary", indexes = {
    @Index(name = "idx_pet_diary_user_identity_pet_id_diary_date", 
           columnList = "user_identity, pet_id, diary_date")
})
@DynamicUpdate
@DynamicInsert
public class PetDiary extends PanacheEntity {

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;

    /**
     * 关联的宠物ID
     */
    @NotNull(message = "宠物ID不能为空")
    @Column(name = "pet_id", nullable = false)
    public Long petId;

    /**
     * 日记日期
     */
    @NotNull(message = "日记日期不能为空")
    @Column(name = "diary_date", nullable = false)
    public LocalDate diaryDate;

    /**
     * 日记标题
     */
    @Column(name = "diary_title")
    public String diaryTitle;

    /**
     * 行为统计摘要（JSON格式）
     * 包含：总活动时长、睡眠时长、进食次数、玩耍时长等统计
     */
    @Column(name = "behavior_summary", columnDefinition = "TEXT")
    public String behaviorSummary;

    /**
     * 客观日志描述
     * AI根据行为日志生成的客观描述
     */
    @Column(name = "objective_log", columnDefinition = "TEXT")
    public String objectiveLog;

    /**
     * 拟人化日记内容
     * 以宠物第一人称视角生成的日记
     */
    @Column(name = "personified_diary", columnDefinition = "TEXT")
    public String personifiedDiary;

    /**
     * 情绪变化趋势（JSON格式）
     * 记录一天中各时段的情绪状态
     */
    @Column(name = "emotion_trend", columnDefinition = "TEXT")
    public String emotionTrend;

    /**
     * 主要情绪状态
     */
    @Column(name = "main_emotion")
    public String mainEmotion;

    /**
     * 活跃度评分（1-10）
     */
    @Column(name = "activity_score")
    public Integer activityScore;

    /**
     * 健康评分（1-10）
     */
    @Column(name = "health_score")
    public Integer healthScore;

    /**
     * 心情评分（1-10）
     */
    @Column(name = "mood_score")
    public Integer moodScore;

    /**
     * 关键时刻图片URLs（JSON数组）
     * 记录当天的精彩瞬间
     */
    @Column(name = "highlight_images", columnDefinition = "TEXT")
    public String highlightImages;

    /**
     * 封面图片URL
     */
    @Column(name = "cover_image", length = 1024)
    public String coverImage;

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
     * 情绪状态枚举
     */
    public enum MainEmotion {
        HAPPY("HAPPY", "开心"),
        CALM("CALM", "平静"),
        ANXIOUS("ANXIOUS", "焦虑"),
        EXCITED("EXCITED", "兴奋"),
        TIRED("TIRED", "疲惫"),
        MIXED("MIXED", "情绪多变");

        private final String code;
        private final String description;

        MainEmotion(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() { return code; }
        public String getDescription() { return description; }

        public static MainEmotion fromCode(String code) {
            for (MainEmotion emotion : values()) {
                if (emotion.code.equals(code)) {
                    return emotion;
                }
            }
            return CALM;
        }
    }

    // ============== 查询方法 ==============

    /**
     * 根据用户ID查找日记
     */
    public static List<PetDiary> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false order by diaryDate desc", userIdentity).list();
    }

    /**
     * 根据宠物ID查找日记
     */
    public static List<PetDiary> findByPetId(Long petId) {
        return find("petId = ?1 and isDeleted = false order by diaryDate desc", petId).list();
    }

    /**
     * 根据宠物ID和日期查找日记
     */
    public static PetDiary findByPetIdAndDate(Long petId, LocalDate diaryDate) {
        return find("petId = ?1 and diaryDate = ?2 and isDeleted = false", petId, diaryDate).firstResult();
    }

    /**
     * 根据日期范围查找日记
     */
    public static List<PetDiary> findByPetIdAndDateRange(Long petId, LocalDate startDate, LocalDate endDate) {
        return find("petId = ?1 and diaryDate >= ?2 and diaryDate <= ?3 and isDeleted = false order by diaryDate desc",
                petId, startDate, endDate).list();
    }

    /**
     * 查找用户最近的日记
     */
    public static List<PetDiary> findRecentByUserIdentity(String userIdentity, int limit) {
        return find("userIdentity = ?1 and isDeleted = false order by diaryDate desc", userIdentity)
                .page(0, limit).list();
    }

    /**
     * 查找宠物最近的日记
     */
    public static List<PetDiary> findRecentByPetId(Long petId, int limit) {
        return find("petId = ?1 and isDeleted = false order by diaryDate desc", petId)
                .page(0, limit).list();
    }

    /**
     * 检查日记是否存在
     */
    public static boolean existsByPetIdAndDate(Long petId, LocalDate diaryDate) {
        return count("petId = ?1 and diaryDate = ?2 and isDeleted = false", petId, diaryDate) > 0;
    }

    /**
     * 统计宠物的日记数量
     */
    public static long countByPetId(Long petId) {
        return count("petId = ?1 and isDeleted = false", petId);
    }

    /**
     * 获取宠物最新的日记
     */
    public static PetDiary findLatestByPetId(Long petId) {
        return find("petId = ?1 and isDeleted = false order by diaryDate desc", petId)
                .firstResult();
    }
}
