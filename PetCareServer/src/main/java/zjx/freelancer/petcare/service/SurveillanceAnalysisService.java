package zjx.freelancer.petcare.service;

import dev.langchain4j.data.image.Image;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.entity.SurveillanceAnalysis;
import zjx.freelancer.petcare.entity.UserDevice;
import zjx.freelancer.petcare.service.llm.SurveillanceAnalyser;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监控分析服务
 * 负责AI分析监控图片并保存结果
 */
@ApplicationScoped
@Slf4j  
public class SurveillanceAnalysisService {
    
    @Inject
    SurveillanceAnalyser surveillanceAnalyser;
    
    /**
     * 分析监控图片
     * @param deviceId 设备ID
     * @param imageUrl 图片URL
     * @param timestamp 时间戳
     * @param analysisType 分析类型
     * @return 分析结果
     */
    @Transactional
    public SurveillanceAnalysis analyzeImage(String deviceId, String imageUrl, LocalDateTime timestamp, String analysisType) {
        try {
            // 获取设备信息
            UserDevice device = UserDevice.findByDeviceId(deviceId);
            if (device == null) {
                log.error("Device not found: {}", deviceId);
                return null;
            }
            
            // 调用AI分析图片
            String analysisResult = performAIAnalysis(imageUrl, analysisType);
            
            // 解析AI分析结果
            AnalysisResult result = parseAnalysisResult(analysisResult);
            
            // 保存分析结果到数据库
            SurveillanceAnalysis analysis = new SurveillanceAnalysis();
            analysis.deviceId = deviceId;
            analysis.userIdentity = device.userIdentity;
            analysis.imageUrl = imageUrl;
            analysis.imageTimestamp = timestamp;
            analysis.analysisType = analysisType;
            analysis.analysisResult = result.getAnalysisResult();
            analysis.confidenceScore = result.getConfidenceScore();
            analysis.detectedObjects = result.getDetectedObjects();
            analysis.alertLevel = result.getAlertLevel();
            analysis.isProcessed = false;
            analysis.isDeleted = false;
            analysis.gmtCreate = LocalDateTime.now();
            analysis.gmtModified = LocalDateTime.now();
            
            analysis.persist();
            
            log.info("Analysis completed for device {}, image {}", deviceId, imageUrl);
            return analysis;
            
        } catch (Exception e) {
            log.error("Error analyzing image for device {}: {}", deviceId, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 执行AI分析
     */
    private String performAIAnalysis(String imageUrl, String analysisType) {
        try {
            return surveillanceAnalyser.analyzeSurveillanceImage(analysisType, new Image.Builder().url(imageUrl).build());
        } catch (Exception e) {
            log.error("Error performing AI analysis: {}", e.getMessage(), e);
            return "AI分析失败: " + e.getMessage();
        }
    }
    
    /**
     * 构建分析提示词
     */
    private String buildAnalysisPrompt(String analysisType) {
        switch (analysisType) {
            case "PET_BEHAVIOR":
                return "请分析这张监控图片中的宠物行为。请描述：1. 宠物的活动状态（睡觉、玩耍、进食等）2. 宠物的情绪状态（开心、焦虑、紧张等）3. 是否有异常行为 4. 环境是否安全。请用JSON格式返回结果，包含confidence（置信度0-1）和alertLevel（告警级别：LOW/MEDIUM/HIGH/CRITICAL）。";
            case "PET_HEALTH":
                return "请分析这张监控图片中宠物的健康状况。请观察：1. 宠物的精神状态 2. 是否有明显的健康问题 3. 宠物的姿势是否正常 4. 是否有异常症状。请用JSON格式返回结果，包含confidence（置信度0-1）和alertLevel（告警级别：LOW/MEDIUM/HIGH/CRITICAL）。";
            case "ENVIRONMENT":
                return "请分析这张监控图片中的环境状况。请观察：1. 环境是否整洁 2. 是否有安全隐患 3. 温度、光线等环境因素 4. 是否有异常物品或情况。请用JSON格式返回结果，包含confidence（置信度0-1）和alertLevel（告警级别：LOW/MEDIUM/HIGH/CRITICAL）。";
            case "SECURITY":
                return "请分析这张监控图片中的安全状况。请观察：1. 是否有陌生人或异常人员 2. 是否有安全威胁 3. 门窗是否正常 4. 是否有异常活动。请用JSON格式返回结果，包含confidence（置信度0-1）和alertLevel（告警级别：LOW/MEDIUM/HIGH/CRITICAL）。";
            default:
                return "请分析这张监控图片。请描述图片中的主要内容，包括：1. 主要对象和活动 2. 环境状况 3. 是否有异常情况 4. 需要关注的问题。请用JSON格式返回结果，包含confidence（置信度0-1）和alertLevel（告警级别：LOW/MEDIUM/HIGH/CRITICAL）。";
        }
    }
    
    /**
     * 解析AI分析结果
     */
    private AnalysisResult parseAnalysisResult(String analysisResult) {
        try {
            // 这里应该解析JSON格式的AI分析结果
            // 暂时返回默认结果
            return new AnalysisResult(
                analysisResult,
                0.8,
                "检测到宠物活动",
                "LOW"
            );
        } catch (Exception e) {
            log.error("Error parsing analysis result: {}", e.getMessage(), e);
            return new AnalysisResult(
                analysisResult,
                0.5,
                "分析结果解析失败",
                "LOW"
            );
        }
    }
    
    /**
     * 获取用户的分析结果
     */
    public List<SurveillanceAnalysis> getUserAnalysisResults(String userIdentity) {
        return SurveillanceAnalysis.findByUserIdentity(userIdentity);
    }
    
    /**
     * 获取设备的分析结果
     */
    public List<SurveillanceAnalysis> getDeviceAnalysisResults(String deviceId) {
        return SurveillanceAnalysis.findByDeviceId(deviceId);
    }
    
    /**
     * 获取告警级别的分析结果
     */
    public List<SurveillanceAnalysis> getAlertAnalysisResults(String alertLevel) {
        return SurveillanceAnalysis.findByAlertLevel(alertLevel);
    }
    
    /**
     * 标记分析结果为已处理
     */
    @Transactional
    public void markAsProcessed(Long analysisId) {
        SurveillanceAnalysis analysis = SurveillanceAnalysis.findById(analysisId);
        if (analysis != null) {
            analysis.isProcessed = true;
            analysis.gmtModified = LocalDateTime.now();
        }
    }
    
    /**
     * 分析结果数据类
     */
    private static class AnalysisResult {
        private String analysisResult;
        private Double confidenceScore;
        private String detectedObjects;
        private String alertLevel;
        
        public AnalysisResult(String analysisResult, Double confidenceScore, String detectedObjects, String alertLevel) {
            this.analysisResult = analysisResult;
            this.confidenceScore = confidenceScore;
            this.detectedObjects = detectedObjects;
            this.alertLevel = alertLevel;
        }
        
        public String getAnalysisResult() {
            return analysisResult;
        }
        
        public Double getConfidenceScore() {
            return confidenceScore;
        }
        
        public String getDetectedObjects() {
            return detectedObjects;
        }
        
        public String getAlertLevel() {
            return alertLevel;
        }
    }
}
