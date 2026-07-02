package zjx.freelancer.petcare.entity;

import com.fasterxml.jackson.core.type.TypeReference;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import zjx.freelancer.petcare.utils.JsonUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 诊断chat实体类
 * 存储诊断过程中的对话记录
 */
@Entity
@Table(name = "diagnosis_chat")
@DynamicUpdate
@DynamicInsert
public class DiagnosisChat extends PanacheEntity {
    
    @NotBlank(message = "会话ID不能为空")
    @Column(name = "session_id", nullable = false)
    public String sessionId;

    @NotNull(message = "消息ID不能为空")
    @Column(name = "msg_id")
    public String msgId;

    @Column(name = "reply_msg_id")
    public String replyMsgId;
    
    @NotNull(message = "角色不能为空")
    @Column(name = "role", nullable = false)
    public String role;
    
    @Column(name = "content", columnDefinition = "JSON")
    public String content;
    
    @Column(name = "message_type")
    public String messageType;
    
    @Column(name = "metadata", columnDefinition = "JSON")
    public String metadata;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    // 聊天角色枚举
    public enum ChatRole {
        USER("用户"),
        AI("AI助手"),
        SYSTEM("系统");

        @Getter
        private final String description;
        
        ChatRole(String description) {
            this.description = description;
        }

        public static ChatRole fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(role -> role.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid chat role: " + value));
        }
        
        public static boolean isValid(String value) {
            if (value == null) return false;
            return Stream.of(values())
                    .anyMatch(role -> role.name().equalsIgnoreCase(value));
        }
    }

    public enum MessageType {
        IMAGE("image"),
        TEXT("text"),
        AUDIO("audio"),
        VIDEO("video"),
        FILE("file");
        
        @Getter
        private final String description;

        MessageType(String description) {
            this.description = description;
        }

        public static MessageType fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(contentType -> contentType.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid content type: " + value));
        }
    }
    
    // 实体类转换方法
    public ChatRole getRoleEnum() {
        return ChatRole.fromString(this.role);
    }
    
    public void setRoleEnum(ChatRole role) {
        this.role = role != null ? role.name() : null;
    }
    
    // 验证方法
    public boolean isValidRole() {
        return ChatRole.isValid(this.role);
    }

    public MessageType getContentTypeEnum() {
        return MessageType.fromString(this.messageType);
    }
    
    // 根据会话ID查找聊天记录
    public static List<DiagnosisChat> findBySessionId(String sessionId) {
        return find("sessionId", sessionId).list();
    }
    
    // 根据会话ID和角色查找聊天记录
    public static List<DiagnosisChat> findBySessionIdAndRole(String sessionId, ChatRole role) {
        return find("sessionId = ?1 and role = ?2", sessionId, role).list();
    }

    public static long deleteBySessionId(String sessionId) {
        return delete("sessionId = ?1",sessionId);
    }
}
