package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 苹果登录请求DTO
 */
@Data
public class AppleAuthRequest {
    
    @NotBlank(message = "身份token不能为空")
    private String identityToken;
    
    private String authorizationCode;
}
