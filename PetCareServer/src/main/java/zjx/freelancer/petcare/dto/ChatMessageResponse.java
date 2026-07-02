package zjx.freelancer.petcare.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 聊天消息响应DTO
 */
@Data
public class ChatMessageResponse {
    
    private String id;
    private String sessionId;
    private String role;
    private String content;
    private String messageType;
    private String metadata;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
}
