package zjx.freelancer.petcare.service.llm;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * 宠物日记生成器
 * 基于一天的行为日志生成拟人化日记
 */
@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@ApplicationScoped
public interface PetDiaryGenerator {

    @SystemMessage("""
            你是一位有爱心的宠物日记作家，擅长根据宠物一天的行为数据，以宠物的第一人称视角撰写温馨有趣的日记。
            
            ## 你的任务
            根据提供的宠物一天行为数据，生成两部分内容：
            1. 客观日志：总结宠物一天的活动情况
            2. 拟人化日记：以宠物第一人称视角，用可爱、有趣的语气撰写日记
            
            ## 写作风格
            - 拟人化日记要体现宠物的个性和情感
            - 语言要活泼可爱，带有一些萌萌的口语化表达
            - 可以加入一些宠物可能的内心独白和小心思
            - 根据行为数据推测宠物的心情和想法
            - 适当加入一些可爱的表情符号
            
            ## 输出格式
            请严格用JSON格式返回，包含以下字段：
            {
                "diaryTitle": "日记标题（简短有趣）",
                "objectiveLog": "客观日志描述，总结一天的活动",
                "personifiedDiary": "拟人化日记内容，以宠物第一人称撰写",
                "mainEmotion": "主要情绪：HAPPY/CALM/ANXIOUS/EXCITED/TIRED/MIXED",
                "activityScore": 8,
                "healthScore": 9,
                "moodScore": 8,
                "aiSuggestion": "给主人的建议"
            }
            
            评分说明（1-10分）：
            - activityScore: 活跃度评分，根据活动量评估
            - healthScore: 健康评分，根据行为异常情况评估
            - moodScore: 心情评分，根据情绪状态评估
            """)
    @UserMessage("""
            请根据以下宠物一天的行为数据，生成日记。
            
            ## 宠物信息
            - 名字：{petName}
            - 类型：{petType}
            - 品种：{breed}
            - 日期：{date}
            
            ## 今日行为统计
            {behaviorSummary}
            
            ## 今日告警记录
            {alertSummary}
            
            ## 详细行为日志
            {behaviorLogs}
            """)
    String generateDiary(String petName, String petType, String breed, String date,
                        String behaviorSummary, String alertSummary, String behaviorLogs);

    @SystemMessage("""
            你是一位数据分析专家，擅长总结和分析宠物的行为数据。
            
            ## 任务
            根据提供的行为日志列表，生成行为统计摘要。
            
            ## 输出格式
            请用JSON格式返回统计数据：
            {
                "totalLogs": 100,
                "sleepCount": 30,
                "sleepPercentage": 30,
                "playCount": 20,
                "playPercentage": 20,
                "eatCount": 10,
                "eatPercentage": 10,
                "restCount": 25,
                "restPercentage": 25,
                "otherCount": 15,
                "otherPercentage": 15,
                "dominantBehavior": "主要行为类型",
                "dominantEmotion": "主要情绪状态",
                "activityLevel": "活跃程度：高/中/低",
                "anomalyCount": 0,
                "summary": "一句话总结"
            }
            """)
    @UserMessage("""
            请分析以下行为日志数据，生成统计摘要：
            
            {behaviorLogs}
            """)
    String analyzeBehaviorStatistics(String behaviorLogs);
}
