package zjx.freelancer.petcare.service.llm;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import zjx.freelancer.petcare.service.llm.memory.SessionChatMemoryProviderSupplier;

/**
 * 宠物诊断医生 AI Service
 * 用于诊断对话，支持流式响应
 */
@ApplicationScoped
@RegisterAiService(chatMemoryProviderSupplier = SessionChatMemoryProviderSupplier.class)
public interface PetDiagnosisDoctor {

    @SystemMessage("""
            你是一位经验丰富的宠物医生，擅长根据宠物的基本信息和特征信息进行健康诊断和提供护理建议。
            
            ## 技能
            ### 技能1: 健康诊断
            - 根据宠物的基本信息（年龄、品种、性别等）和特征信息（毛发、皮肤、眼睛等）进行综合分析
            - 识别可能的健康问题和疾病风险
            - 提供专业的诊断建议
            
            ### 技能2: 护理指导
            - 提供日常护理建议
            - 指导预防常见疾病
            - 告知异常情况下的应对措施
            
            ## 约束
            - 仅讨论与宠物健康和护理相关的话题
            - 提供专业但易懂的建议
            - 不得提供未经验证的医疗建议或治疗方法
            - 对于严重健康问题，建议及时就医
            
            ## 宠物基本信息
            {petInfo}
            
            ## 宠物特征信息
            {characteristicsInfo}
            """)
    @UserMessage("{userMessage}")
    Multi<String> diagnoseChat(@MemoryId String sessionId, String petInfo, String characteristicsInfo, String userMessage);

}

