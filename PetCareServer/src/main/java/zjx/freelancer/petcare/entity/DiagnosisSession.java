package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.stream.Stream;

/**
 * 诊断会话实体类
 * 管理一次完整的诊断对话会话
 */
@Entity
@Table(name = "diagnosis_sessions")
@DynamicUpdate
@DynamicInsert
public class DiagnosisSession extends PanacheEntity {
    
    @NotBlank(message = "会话ID不能为空")
    @Column(name = "session_id", unique = true, nullable = false)
    public String sessionId;
    
    @NotNull(message = "宠物ID不能为空")
    @Column(name = "pet_id", nullable = false)
    public Long petId;
    
    @Column(name = "title", length = 200)
    public String title;
    
    @Column(name = "status", nullable = false)
    public String status;
    
    @Column(name = "report_text", columnDefinition = "TEXT")
    public String reportText;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    // 会话状态枚举
    public enum SessionStatus {
        ACTIVE("进行中"),
        COMPLETED("已完成"),
        CANCELLED("已取消"),
        DELETED("已删除");
        
        private final String description;
        
        SessionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
        
        public static SessionStatus fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(status -> status.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid session status: " + value));
        }
        
        public static boolean isValid(String value) {
            if (value == null) return false;
            return Stream.of(values())
                    .anyMatch(status -> status.name().equalsIgnoreCase(value));
        }
    }
    
    // 实体类转换方法
    public SessionStatus getStatusEnum() {
        return SessionStatus.fromString(this.status);
    }
    
    public void setStatusEnum(SessionStatus status) {
        this.status = status != null ? status.name() : null;
    }
    
    // 验证方法
    public boolean isValidStatus() {
        return SessionStatus.isValid(this.status);
    }
    
    // 根据会话ID查找会话
    public static DiagnosisSession findBySessionId(String sessionId) {
        return find("sessionId", sessionId).firstResult();
    }
    
    // 根据用户ID查找会话列表
    public static java.util.List<DiagnosisSession> findByPetId(Long petId) {
        return find("petId", petId).list();
    }
    
    // 根据用户ID和状态查找会话列表
    public static java.util.List<DiagnosisSession> findByUserIdAndStatus(Long petId, SessionStatus status) {
        return find("petId = ?1 and status = ?2", petId, status).list();
    }
    
    // 根据会话ID和用户ID查找会话（确保用户只能访问自己的会话）
    public static DiagnosisSession findBySessionIdAndPetId(String sessionId, Long petId) {
        return find("sessionId = ?1 and petId = ?2", sessionId, petId).firstResult();
    }
}
