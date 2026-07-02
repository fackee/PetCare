package zjx.freelancer.petcare.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import java.util.List;

/**
 * 行为分析结果DTO
 * AI分析宠物行为后返回的结构化数据
 */
@Data
public class BehaviorAnalysisResult {

    /**
     * 画面中是否存在宠物
     */
    private Boolean hasPet;

    /**
     * 行为类型：SLEEPING/PLAYING/EATING/DRINKING/RESTING/WALKING/RUNNING/GROOMING/EXPLORING/HIDING/OTHER
     */
    private String behaviorType;

    /**
     * 情绪状态：HAPPY/CALM/ANXIOUS/EXCITED/TIRED/SCARED/ANGRY/UNKNOWN
     */
    private String emotionState;

    /**
     * 详细的分析结果描述
     */
    private String analysisResult;

    /**
     * 分析摘要（简短描述）
     */
    private String analysisSummary;

    /**
     * 置信度（0-1之间的浮点数）
     */
    private Double confidence;

    /**
     * 检测到的对象或现象
     */
    private String detectedObjects;

    /**
     * 兼容AI返回数组格式的detectedObjects
     */
    @JsonSetter("detectedObjects")
    public void setDetectedObjectsFromJson(Object value) {
        if (value instanceof String) {
            this.detectedObjects = (String) value;
        } else if (value instanceof List) {
            this.detectedObjects = String.join(", ", ((List<?>) value).stream()
                    .map(Object::toString)
                    .toList());
        } else if (value != null) {
            this.detectedObjects = value.toString();
        }
    }

    /**
     * 是否需要告警
     */
    private Boolean needAlert;

    /**
     * 告警类型：HEALTH/BEHAVIOR/SAFETY/ENVIRONMENT/FEEDING/ACTIVITY/ABSENCE/LONG_SLEEP/STRANGER
     */
    private String alertType;

    /**
     * 告警级别：LOW/MEDIUM/HIGH/CRITICAL
     */
    private String alertLevel;

    /**
     * 告警标题
     */
    private String alertTitle;

    /**
     * 告警消息
     */
    private String alertMessage;

    /**
     * 是否有异常行为
     */
    private Boolean hasAnomaly;

    /**
     * 异常描述
     */
    private String anomalyDescription;

    /**
     * 环境信息（JSON格式）
     */
    private String environmentInfo;
}

