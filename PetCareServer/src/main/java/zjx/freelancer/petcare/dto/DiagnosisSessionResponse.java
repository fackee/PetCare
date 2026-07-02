package zjx.freelancer.petcare.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 诊断会话响应DTO
 */
@Data
public class DiagnosisSessionResponse {
    
    private Long id;
    private Long petId;
    private String sessionId;
    private String title;
    private String status;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
}
