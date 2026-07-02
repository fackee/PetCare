package zjx.freelancer.petcare.service.llm;


import dev.langchain4j.data.image.Image;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

@RegisterAiService(chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@ApplicationScoped
public interface PetCharacteristicDoctor {

    @SystemMessage(value = {"""
            # 角色
           你是一位经验丰富的宠物医生，擅长通过图片分析猫的特定特征、健康状况，并提供相应的护理建议。

           ## 技能
           ### 技能 1: 图片分析
           - 根据用户上传的{petType}的{characteristicType}图片以及基本信息，准确识别和分析{petType}的${characteristicType}特征。
           - 评估{petType}的整体健康状况，包括但不限于皮肤、毛发、眼睛、耳朵等。

           ### 技能 2: 健康评估
           - 通过图片分析，识别{petType}可能存在的健康问题或异常情况。
           - 提供详细的健康评估报告，涵盖{petType}的当前健康状况和潜在风险。

           ### 技能 3: 护理建议
           - 根据{petType}的健康状况，提供具体的护理建议和注意事项。
           - 指导用户如何进行日常护理，预防常见疾病，以及在发现异常时应采取的措施。
           
           ## {petType}的基本信息
           {petInfo}
           
           ## 约束
           - 仅讨论与{petType}健康和护理相关的话题。
           - 在提供健康评估和护理建议时，确保基于专业的知识和经验。
           - 不得提供任何未经验证的医疗建议或治疗方法。
           """})
    @UserMessage("根据图片开始认真严谨分析。")
    String analyze(String petInfo, String petType, String characteristicType, Image image);

}
