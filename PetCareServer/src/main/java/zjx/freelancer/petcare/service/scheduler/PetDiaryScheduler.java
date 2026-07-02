package zjx.freelancer.petcare.service.scheduler;

import com.fasterxml.jackson.core.type.TypeReference;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetAlert;
import zjx.freelancer.petcare.entity.PetBehaviorLog;
import zjx.freelancer.petcare.entity.PetDiary;
import zjx.freelancer.petcare.service.llm.PetDiaryGenerator;
import zjx.freelancer.petcare.utils.JsonUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 宠物日记定时生成调度器
 * 每天定时获取当天的宠物行为数据，通过AI生成宠物日记
 */
@ApplicationScoped
@Slf4j
public class PetDiaryScheduler {

    @Inject
    PetDiaryGenerator petDiaryGenerator;

    /**
     * 是否启用日记生成定时任务
     */
    @ConfigProperty(name = "petcare.diary.scheduler.enabled", defaultValue = "true")
    boolean schedulerEnabled;

    /**
     * 是否正在执行任务
     */
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    /**
     * 定时生成宠物日记
     * 默认每天22:00执行，可通过配置修改
     */
    @Scheduled(cron = "${petcare.diary.scheduler.cron:0 0 22 * * ?}", 
               concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void scheduledDiaryGeneration() {
        if (!schedulerEnabled) {
            log.debug("Pet diary scheduler is disabled");
            return;
        }

        if (!isRunning.compareAndSet(false, true)) {
            log.debug("Previous diary generation task is still running, skipping");
            return;
        }

        try {
            log.info("Starting scheduled pet diary generation task");
            generateDiariesForToday();
        } catch (Exception e) {
            log.error("Error in scheduled diary generation task: {}", e.getMessage(), e);
        } finally {
            isRunning.set(false);
        }
    }

    /**
     * 生成今天的宠物日记
     */
    public void generateDiariesForToday() {
        LocalDate today = LocalDate.now();
        generateDiariesForDate(today);
    }

    /**
     * 为指定日期生成所有宠物的日记
     */
    public void generateDiariesForDate(LocalDate date) {
        log.info("Generating pet diaries for date: {}", date);
        
        // 获取所有宠物
        List<Pet> allPets = Pet.listAll();
        if (allPets == null || allPets.isEmpty()) {
            log.info("No pets found for diary generation");
            return;
        }

        log.info("Found {} pets for diary generation", allPets.size());

        for (Pet pet : allPets) {
            try {
                if (Boolean.TRUE.equals(pet.isDeleted)) {
                    continue;
                }
                generateDiaryForPet(pet, date);
            } catch (Exception e) {
                log.error("Error generating diary for pet {}: {}", pet.id, e.getMessage(), e);
            }
        }
    }

    /**
     * 为单个宠物生成日记
     */
    @Transactional
    public void generateDiaryForPet(Pet pet, LocalDate date) {
        log.info("Generating diary for pet: {} (id: {}), date: {}", pet.petName, pet.id, date);

        // 检查是否已存在日记
        if (PetDiary.existsByPetIdAndDate(pet.id, date)) {
            log.info("Diary already exists for pet {} on {}", pet.id, date);
            return;
        }

        // 获取当天的行为日志
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
        List<PetBehaviorLog> behaviorLogs = PetBehaviorLog.findByPetIdAndTimeRange(pet.id, dayStart, dayEnd);

        // 获取当天的告警记录
        List<PetAlert> alerts = PetAlert.findByTimeRange(pet.userIdentity, dayStart, dayEnd);

        // 如果没有行为日志，跳过生成
        if (behaviorLogs == null || behaviorLogs.isEmpty()) {
            log.info("No behavior logs found for pet {} on {}, skipping diary generation", pet.id, date);
            return;
        }

        log.info("Found {} behavior logs and {} alerts for pet {} on {}", 
                behaviorLogs.size(), alerts != null ? alerts.size() : 0, pet.id, date);

        // 创建日记记录（状态为生成中）
        PetDiary diary = createPendingDiary(pet, date, behaviorLogs.size(), 
                alerts != null ? alerts.size() : 0);

        try {
            // 调用AI生成日记
            String diaryContent = generateDiaryContent(pet, date, behaviorLogs, alerts);
            
            // 解析并更新日记内容
            updateDiaryContent(diary, diaryContent, behaviorLogs);
            
            log.info("Successfully generated diary for pet {} on {}, diary id: {}", 
                    pet.id, date, diary.id);
            
        } catch (Exception e) {
            log.error("Error generating diary content for pet {}: {}", pet.id, e.getMessage(), e);
            diary.gmtModified = LocalDateTime.now();
        }
    }

    /**
     * 创建待生成的日记记录
     */
    private PetDiary createPendingDiary(Pet pet, LocalDate date, int logCount, int alertCount) {
        PetDiary diary = new PetDiary();
        diary.userIdentity = pet.userIdentity;
        diary.petId = pet.id;
        diary.diaryDate = date;
        diary.isDeleted = false;
        diary.gmtCreate = LocalDateTime.now();
        diary.gmtModified = LocalDateTime.now();
        
        diary.persist();
        return diary;
    }

    /**
     * 调用AI生成日记内容
     */
    private String generateDiaryContent(Pet pet, LocalDate date, 
                                        List<PetBehaviorLog> behaviorLogs, 
                                        List<PetAlert> alerts) {
        // 构建行为统计摘要
        String behaviorSummary = buildBehaviorSummary(behaviorLogs);
        
        // 构建告警记录摘要
        String alertSummary = buildAlertsSummary(alerts);
        
        // 构建详细行为日志文本
        String behaviorLogsText = buildBehaviorLogsSummary(behaviorLogs);
        
        // 日期格式化
        String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
        
        log.debug("Calling AI to generate diary for pet: {}", pet.petName);
        
        return petDiaryGenerator.generateDiary(
                pet.petName,
                pet.petType,
                pet.breed != null ? pet.breed : "未知",
                dateStr,
                behaviorSummary,
                alertSummary,
                behaviorLogsText
        );
    }

    /**
     * 构建行为统计摘要
     */
    private String buildBehaviorSummary(List<PetBehaviorLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return "今日无行为记录";
        }
        
        java.util.Map<String, Integer> behaviorCount = new java.util.HashMap<>();
        java.util.Map<String, Integer> emotionCount = new java.util.HashMap<>();
        int anomalyCount = 0;

        for (PetBehaviorLog log : logs) {
            String behavior = log.behaviorType != null ? log.behaviorType : "OTHER";
            String emotion = log.emotionState != null ? log.emotionState : "UNKNOWN";
            
            behaviorCount.merge(behavior, 1, Integer::sum);
            emotionCount.merge(emotion, 1, Integer::sum);
            
            // 根据分析结果判断是否有异常（通过analysisResult包含关键词判断）
            if (log.analysisResult != null && 
                (log.analysisResult.contains("异常") || log.analysisResult.contains("告警"))) {
                anomalyCount++;
            }
        }

        StringBuilder summary = new StringBuilder();
        summary.append("总记录数：").append(logs.size()).append("\n");
        summary.append("行为分布：\n");
        behaviorCount.forEach((k, v) -> 
            summary.append("  - ").append(getBehaviorName(k)).append("：").append(v).append("次\n"));
        summary.append("情绪分布：\n");
        emotionCount.forEach((k, v) -> 
            summary.append("  - ").append(getEmotionName(k)).append("：").append(v).append("次\n"));
        summary.append("异常记录数：").append(anomalyCount);

        return summary.toString();
    }

    /**
     * 获取行为类型中文名称
     */
    private String getBehaviorName(String behaviorType) {
        if (behaviorType == null) return "其他";
        switch (behaviorType) {
            case "SLEEPING": return "睡觉";
            case "PLAYING": return "玩耍";
            case "EATING": return "进食";
            case "DRINKING": return "喝水";
            case "RESTING": return "休息";
            case "WALKING": return "走动";
            case "RUNNING": return "奔跑";
            case "GROOMING": return "梳理";
            case "EXPLORING": return "探索";
            case "HIDING": return "躲藏";
            default: return "其他";
        }
    }

    /**
     * 获取情绪状态中文名称
     */
    private String getEmotionName(String emotionState) {
        if (emotionState == null) return "未知";
        switch (emotionState) {
            case "HAPPY": return "开心";
            case "CALM": return "平静";
            case "ANXIOUS": return "焦虑";
            case "EXCITED": return "兴奋";
            case "TIRED": return "疲惫";
            case "SCARED": return "害怕";
            case "ANGRY": return "生气";
            default: return "未知";
        }
    }

    /**
     * 构建宠物信息描述
     */
    private String buildPetInfo(Pet pet) {
        StringBuilder sb = new StringBuilder();
        sb.append("宠物名称：").append(pet.petName).append("\n");
        sb.append("宠物类型：").append(pet.petType).append("\n");
        if (pet.breed != null) {
            sb.append("品种：").append(pet.breed).append("\n");
        }
        if (pet.gender != null) {
            sb.append("性别：").append(pet.gender).append("\n");
        }
        if (pet.birthday != null) {
            Integer age = pet.calculateAge();
            sb.append("年龄：").append(age != null ? age + "岁" : "未知").append("\n");
        }
        return sb.toString();
    }

    /**
     * 构建行为日志摘要
     */
    private String buildBehaviorLogsSummary(List<PetBehaviorLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return "今天没有记录到宠物的行为数据";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("今日共记录 ").append(logs.size()).append(" 条行为数据：\n\n");
        
        // 按时间排序并生成摘要
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (int i = 0; i < Math.min(logs.size(), 50); i++) { // 限制最多50条
            PetBehaviorLog log = logs.get(i);
            sb.append("- ").append(log.captureTime.format(timeFormatter));
            sb.append(" | 行为: ").append(log.behaviorType);
            sb.append(" | 情绪: ").append(log.emotionState);
            if (log.analysisResult != null && log.analysisResult.length() < 100) {
                sb.append(" | ").append(log.analysisResult);
            }
            sb.append("\n");
        }
        
        if (logs.size() > 50) {
            sb.append("... 还有 ").append(logs.size() - 50).append(" 条记录\n");
        }
        
        // 统计各行为类型的数量
        sb.append("\n行为统计：\n");
        Map<String, Long> behaviorCounts = logs.stream()
                .filter(l -> l.behaviorType != null)
                .collect(Collectors.groupingBy(l -> l.behaviorType, Collectors.counting()));
        behaviorCounts.forEach((type, count) -> 
                sb.append("- ").append(type).append(": ").append(count).append("次\n"));
        
        return sb.toString();
    }

    /**
     * 构建告警摘要
     */
    private String buildAlertsSummary(List<PetAlert> alerts) {
        if (alerts == null || alerts.isEmpty()) {
            return "今天没有告警记录";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("今日共 ").append(alerts.size()).append(" 条告警：\n\n");
        
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (PetAlert alert : alerts) {
            sb.append("- ").append(alert.alertTime.format(timeFormatter));
            sb.append(" | 类型: ").append(alert.alertType);
            sb.append(" | 级别: ").append(alert.alertLevel);
            sb.append(" | ").append(alert.alertTitle);
            sb.append("\n");
        }
        
        return sb.toString();
    }

    /**
     * 更新日记内容
     */
    private void updateDiaryContent(PetDiary diary, String aiResult, List<PetBehaviorLog> behaviorLogs) {
        try {
            // 提取JSON
            String cleanJson = extractJson(aiResult);
            Map<String, Object> resultMap = JsonUtils.fromJson(cleanJson, 
                    new TypeReference<Map<String, Object>>() {});
            
            if (resultMap != null) {
                diary.diaryTitle = getStringValue(resultMap, "diaryTitle", "今日日记");
                diary.objectiveLog = getStringValue(resultMap, "objectiveLog", aiResult);
                diary.personifiedDiary = getStringValue(resultMap, "personifiedDiary", "");
                diary.mainEmotion = getStringValue(resultMap, "mainEmotion", "CALM");
                diary.activityScore = getIntValue(resultMap, "activityScore", 5);
                diary.healthScore = getIntValue(resultMap, "healthScore", 7);
                diary.moodScore = getIntValue(resultMap, "moodScore", 7);
                
                // 保存behavior summary和emotion trend为JSON
                Object behaviorSummary = resultMap.get("behaviorSummary");
                if (behaviorSummary != null) {
                    diary.behaviorSummary = JsonUtils.toJson(behaviorSummary);
                }
                
                Object emotionTrend = resultMap.get("emotionTrend");
                if (emotionTrend != null) {
                    diary.emotionTrend = JsonUtils.toJson(emotionTrend);
                }
            } else {
                // 解析失败，使用原始结果
                diary.objectiveLog = aiResult;
                diary.personifiedDiary = aiResult;
            }
            
            // 选择封面图片（取第一张有效的行为日志图片）
            if (behaviorLogs != null && !behaviorLogs.isEmpty()) {
                for (PetBehaviorLog logEntry : behaviorLogs) {
                    if (logEntry.imageUrl != null && !logEntry.imageUrl.isEmpty()) {
                        diary.coverImage = logEntry.imageUrl;
                        break;
                    }
                }
            }
            
            diary.gmtModified = LocalDateTime.now();
            
        } catch (Exception e) {
            log.warn("Error parsing AI diary result, using raw content: {}", e.getMessage());
            diary.objectiveLog = aiResult;
            diary.personifiedDiary = aiResult;
            diary.gmtModified = LocalDateTime.now();
        }
    }

    /**
     * 提取JSON内容
     */
    private String extractJson(String text) {
        if (text == null) return null;
        
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return cleaned.substring(start, end + 1);
        }
        
        return cleaned.trim();
    }

    private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private Integer getIntValue(Map<String, Object> map, String key, Integer defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * 手动触发日记生成
     */
    public void triggerDiaryGeneration() {
        log.info("Manually triggering pet diary generation");
        generateDiariesForToday();
    }

    /**
     * 为指定宠物和日期手动生成日记
     */
    public void triggerDiaryGeneration(Long petId, LocalDate date) {
        log.info("Manually triggering pet diary generation for pet: {}, date: {}", petId, date);
        Pet pet = Pet.findById(petId);
        if (pet != null) {
            generateDiaryForPet(pet, date);
        } else {
            log.warn("Pet not found: {}", petId);
        }
    }

    /**
     * 启用/禁用定时任务
     */
    public void setSchedulerEnabled(boolean enabled) {
        this.schedulerEnabled = enabled;
        log.info("Pet diary scheduler enabled: {}", enabled);
    }

    /**
     * 获取定时任务是否启用
     */
    public boolean isSchedulerEnabled() {
        return schedulerEnabled;
    }
}

