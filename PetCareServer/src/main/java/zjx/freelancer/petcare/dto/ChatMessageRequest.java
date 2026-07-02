package zjx.freelancer.petcare.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

/**
 * 聊天消息请求DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatMessageRequest {

    private String userIdentity;

    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    @NotBlank(message = "会话ID不能为空")
    private String sessionId;
    
    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String imageUrl;

    private String videoUrl;

    private String voiceUrl;
    
    @NotNull(message = "消息类型不能为空")
    @JsonProperty("messageType")
    @JsonAlias("MessageType")
    private String messageType;
    
    private String metadata;
}
