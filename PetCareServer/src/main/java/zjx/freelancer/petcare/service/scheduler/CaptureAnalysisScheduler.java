package zjx.freelancer.petcare.service.scheduler;

import com.fasterxml.jackson.core.type.TypeReference;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import zjx.freelancer.petcare.dto.BehaviorAnalysisResult;
import zjx.freelancer.petcare.dto.ys.AuthTokenData;
import zjx.freelancer.petcare.entity.AuthorizedDevice;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetAlert;
import zjx.freelancer.petcare.entity.PetBehaviorLog;
import zjx.freelancer.petcare.service.YsIntegratedService;
import zjx.freelancer.petcare.service.llm.SurveillanceAnalyser;
import zjx.freelancer.petcare.utils.JsonUtils;
import dev.langchain4j.data.image.Image;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 定时抓拍分析调度器
 * 定时获取授权设备的抓拍图片并进行AI分析
 * 保存行为日志到 PetBehaviorLog，如需告警则保存到 PetAlert
 */
@ApplicationScoped
@Slf4j
public class CaptureAnalysisScheduler {

    @Inject
    YsIntegratedService ysIntegratedService;

    @Inject
    SurveillanceAnalyser surveillanceAnalyser;

    /**
     * 是否启用定时抓拍分析
     */
    @ConfigProperty(name = "petcare.capture.scheduler.enabled", defaultValue = "true")
    boolean schedulerEnabled;

    /**
     * 是否正在执行任务（防止任务重叠）
     */
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    /**
     * 定时抓拍分析任务
     * 默认每秒执行一次，可通过配置修改
     */
    @Scheduled(every = "${petcare.capture.scheduler.interval:1s}", 
               concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void scheduledCaptureAnalysis() {
        if (!schedulerEnabled) {
            log.debug("Capture analysis scheduler is disabled");
            return;
        }

        // 防止任务重叠执行
        if (!isRunning.compareAndSet(false, true)) {
            log.debug("Previous capture analysis task is still running, skipping this execution");
            return;
        }

        try {
            log.debug("Starting scheduled capture analysis task");
            executeCaptureAnalysis();
        } catch (Exception e) {
            log.error("Error in scheduled capture analysis task: {}", e.getMessage(), e);
        } finally {
            isRunning.set(false);
        }
    }

    /**
     * 执行抓拍分析
     */
    private void executeCaptureAnalysis() {
        // 1. 获取所有授权的设备
        List<AuthorizedDevice> authorizedDevices = AuthorizedDevice.listAll();
        
        if (authorizedDevices == null || authorizedDevices.isEmpty()) {
            log.debug("No authorized devices found for capture analysis");
            return;
        }

        log.info("Found {} authorized devices for capture analysis", authorizedDevices.size());

        // 2. 获取应用访问令牌
        AuthTokenData tokenData = ysIntegratedService.getAppClientAccessToken();
        if (tokenData == null || tokenData.getAccessToken() == null) {
            log.error("Failed to get access token for capture analysis");
            return;
        }
        String accessToken = tokenData.getAccessToken();

        // 3. 遍历每个设备进行抓拍和分析
        for (AuthorizedDevice device : authorizedDevices) {
            try {
                processSingleDevice(accessToken, device);
            } catch (Exception e) {
                log.error("Error processing device {}: {}", device.deviceSerial, e.getMessage(), e);
                // 继续处理下一个设备
            }
        }
    }

    /**
     * 处理单个设备的抓拍和分析
     */
    @Transactional
    void processSingleDevice(String accessToken, AuthorizedDevice device) {
        if (device.deviceSerial == null || device.deviceSerial.isEmpty()) {
            log.warn("Device serial is empty for device id: {}", device.id);
            return;
        }

        log.debug("Processing capture for device: {}, channel: {}", 
                device.deviceSerial, device.channelNo);

        // 1. 调用萤石云抓拍接口
        String imageUrl = ysIntegratedService.captureDevice(
                accessToken, 
                device.deviceSerial, 
                device.channelNo != null ? device.channelNo : 1
        );

        if (imageUrl == null || imageUrl.isEmpty()) {
            log.warn("Failed to capture image for device: {}", device.deviceSerial);
            return;
        }

        log.info("Successfully captured image for device: {}, imageUrl: {}", 
                device.deviceSerial, imageUrl);

        // 2. AI分析抓拍图片
        BehaviorAnalysisResult analysisResult = performBehaviorAnalysis(imageUrl);
        if (analysisResult == null) {
            log.warn("Failed to analyze image for device: {}", device.deviceSerial);
            return;
        }

        // 3. 检查画面中是否存在宠物，如果没有宠物则跳过记录
        if (!Boolean.TRUE.equals(analysisResult.getHasPet())) {
            log.debug("No pet detected in image for device: {}, skipping record", device.deviceSerial);
            return;
        }

        // 4. 获取用户的宠物（取第一个宠物，后续可优化为设备关联宠物）
        Pet pet = findUserPet(device.userIdentity);

        // 5. 保存行为分析日志
        PetBehaviorLog behaviorLog = saveBehaviorLog(device, pet, imageUrl, analysisResult);

        // 6. 如果需要告警，保存告警记录
        if (Boolean.TRUE.equals(analysisResult.getNeedAlert())) {
            saveAlert(device, pet, behaviorLog, analysisResult);
        }
    }

    /**
     * 执行AI行为分析
     */
    private BehaviorAnalysisResult performBehaviorAnalysis(String imageUrl) {
        try {
            log.debug("Performing AI behavior analysis for image: {}", imageUrl);
            String jsonResult = surveillanceAnalyser.analyzePetBehavior(
                    new Image.Builder().url(imageUrl).build()
            );
            
            log.debug("AI analysis raw result: {}", jsonResult);
            
            // 解析JSON结果
            return parseAnalysisResult(jsonResult);
        } catch (Exception e) {
            log.error("Error performing AI behavior analysis: {}", e.getMessage(), e);
            return createDefaultAnalysisResult();
        }
    }

    /**
     * 解析AI分析结果
     */
    private BehaviorAnalysisResult parseAnalysisResult(String jsonResult) {
        try {
            if (jsonResult == null || jsonResult.isEmpty()) {
                return createDefaultAnalysisResult();
            }
            
            // 提取JSON部分（去除可能的markdown代码块标记）
            String cleanJson = extractJson(jsonResult);
            
            BehaviorAnalysisResult result = JsonUtils.fromJson(cleanJson, 
                    new TypeReference<BehaviorAnalysisResult>() {});
            
            if (result != null) {
                // 设置默认值
                if (result.getConfidence() == null) result.setConfidence(0.8);
                if (result.getAlertLevel() == null) result.setAlertLevel("LOW");
                if (result.getNeedAlert() == null) result.setNeedAlert(false);
                if (result.getHasAnomaly() == null) result.setHasAnomaly(false);
                return result;
            }
        } catch (Exception e) {
            log.warn("Failed to parse AI analysis result as JSON: {}, falling back to regex parsing", e.getMessage());
        }
        
        // 如果JSON解析失败，使用正则提取
        return parseWithRegex(jsonResult);
    }

    /**
     * 提取JSON内容
     */
    private String extractJson(String text) {
        if (text == null) return null;
        
        // 去除markdown代码块标记
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        // 找到JSON对象的开始和结束
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return cleaned.substring(start, end + 1);
        }
        
        return cleaned.trim();
    }

    /**
     * 使用正则表达式解析结果
     */
    private BehaviorAnalysisResult parseWithRegex(String text) {
        BehaviorAnalysisResult result = new BehaviorAnalysisResult();
        
        result.setBehaviorType(extractField(text, "behaviorType", "OTHER"));
        result.setEmotionState(extractField(text, "emotionState", "UNKNOWN"));
        result.setAnalysisResult(extractField(text, "analysisResult", text));
        result.setAnalysisSummary(extractField(text, "analysisSummary", "行为分析"));
        result.setConfidence(extractDoubleField(text, "confidence", 0.8));
        result.setDetectedObjects(extractField(text, "detectedObjects", ""));
        result.setNeedAlert(extractBooleanField(text, "needAlert", false));
        result.setAlertType(extractField(text, "alertType", null));
        result.setAlertLevel(extractField(text, "alertLevel", "LOW"));
        result.setAlertTitle(extractField(text, "alertTitle", null));
        result.setAlertMessage(extractField(text, "alertMessage", null));
        result.setHasAnomaly(extractBooleanField(text, "hasAnomaly", false));
        result.setAnomalyDescription(extractField(text, "anomalyDescription", null));
        result.setEnvironmentInfo(extractField(text, "environmentInfo", null));
        
        return result;
    }

    private String extractField(String text, String fieldName, String defaultValue) {
        try {
            String pattern = "\"" + fieldName + "\"\\s*:\\s*\"([^\"]+)\"";
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher matcher = regex.matcher(text);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            log.debug("Could not extract field {}: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }

    private Double extractDoubleField(String text, String fieldName, Double defaultValue) {
        try {
            String pattern = "\"" + fieldName + "\"\\s*:\\s*([0-9.]+)";
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher matcher = regex.matcher(text);
            if (matcher.find()) {
                return Double.parseDouble(matcher.group(1));
            }
        } catch (Exception e) {
            log.debug("Could not extract double field {}: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }

    private Boolean extractBooleanField(String text, String fieldName, Boolean defaultValue) {
        try {
            String pattern = "\"" + fieldName + "\"\\s*:\\s*(true|false)";
            java.util.regex.Pattern regex = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher matcher = regex.matcher(text);
            if (matcher.find()) {
                return Boolean.parseBoolean(matcher.group(1));
            }
        } catch (Exception e) {
            log.debug("Could not extract boolean field {}: {}", fieldName, e.getMessage());
        }
        return defaultValue;
    }

    /**
     * 创建默认分析结果
     */
    private BehaviorAnalysisResult createDefaultAnalysisResult() {
        BehaviorAnalysisResult result = new BehaviorAnalysisResult();
        result.setBehaviorType("OTHER");
        result.setEmotionState("UNKNOWN");
        result.setAnalysisResult("分析失败");
        result.setAnalysisSummary("无法完成分析");
        result.setConfidence(0.5);
        result.setAlertLevel("LOW");
        result.setNeedAlert(false);
        result.setHasAnomaly(false);
        return result;
    }

    /**
     * 查找用户的宠物
     */
    private Pet findUserPet(String userIdentity) {
        try {
            List<Pet> pets = Pet.findByUserIdentity(userIdentity);
            if (pets != null && !pets.isEmpty()) {
                return pets.get(0);
            }
        } catch (Exception e) {
            log.debug("Could not find pet for user {}: {}", userIdentity, e.getMessage());
        }
        return null;
    }

    /**
     * 保存行为分析日志
     */
    private PetBehaviorLog saveBehaviorLog(AuthorizedDevice device, Pet pet, 
                                           String imageUrl, BehaviorAnalysisResult result) {
        try {
            PetBehaviorLog log = new PetBehaviorLog();
            log.userIdentity = device.userIdentity;
            log.petId = pet != null ? pet.id : null;
            log.deviceSerial = device.deviceSerial;
            log.deviceName = device.deviceName;
            log.imageUrl = imageUrl;
            log.captureTime = LocalDateTime.now();
            log.behaviorType = result.getBehaviorType();
            log.emotionState = result.getEmotionState();
            log.analysisResult = result.getAnalysisResult();
            log.detectedObjects = result.getDetectedObjects();
            log.isDeleted = false;
            log.gmtCreate = LocalDateTime.now();
            log.gmtModified = LocalDateTime.now();
            
            log.persist();
            
            CaptureAnalysisScheduler.log.info("Saved behavior log for device: {}, log id: {}", 
                    device.deviceSerial, log.id);
            
            return log;
        } catch (Exception e) {
            CaptureAnalysisScheduler.log.error("Error saving behavior log for device {}: {}", 
                    device.deviceSerial, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 保存告警记录
     */
    private void saveAlert(AuthorizedDevice device, Pet pet, 
                          PetBehaviorLog behaviorLog, BehaviorAnalysisResult result) {
        try {
            PetAlert alert = new PetAlert();
            alert.userIdentity = device.userIdentity;
            alert.petId = pet != null ? pet.id : null;
            alert.behaviorLogId = behaviorLog != null ? behaviorLog.id : null;
            alert.alertType = result.getAlertType() != null ? result.getAlertType() : "BEHAVIOR";
            alert.alertLevel = result.getAlertLevel() != null ? result.getAlertLevel() : "MEDIUM";
            alert.alertTitle = result.getAlertTitle() != null ? result.getAlertTitle() : "宠物行为提醒";
            alert.alertMessage = result.getAlertMessage() != null ? result.getAlertMessage() : result.getAnalysisSummary();
            alert.imageUrl = behaviorLog != null ? behaviorLog.imageUrl : null;
            alert.alertTime = LocalDateTime.now();
            alert.isRead = false;
            alert.isDeleted = false;
            alert.gmtCreate = LocalDateTime.now();
            alert.gmtModified = LocalDateTime.now();
            
            alert.persist();
            
            log.info("Saved alert for device: {}, alert id: {}, type: {}, level: {}", 
                    device.deviceSerial, alert.id, alert.alertType, alert.alertLevel);
            
        } catch (Exception e) {
            log.error("Error saving alert for device {}: {}", 
                    device.deviceSerial, e.getMessage(), e);
        }
    }

    /**
     * 手动触发抓拍分析（可用于测试或手动执行）
     */
    public void triggerCaptureAnalysis() {
        log.info("Manually triggering capture analysis");
        executeCaptureAnalysis();
    }

    /**
     * 启用/禁用定时任务
     */
    public void setSchedulerEnabled(boolean enabled) {
        this.schedulerEnabled = enabled;
        log.info("Capture analysis scheduler enabled: {}", enabled);
    }

    /**
     * 获取定时任务是否启用
     */
    public boolean isSchedulerEnabled() {
        return schedulerEnabled;
    }
}
