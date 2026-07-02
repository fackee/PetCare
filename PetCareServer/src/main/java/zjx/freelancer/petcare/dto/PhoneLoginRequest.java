package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 阿里云一键登录请求 DTO
 */
@Data
public class PhoneLoginRequest {

    @NotBlank(message = "accessToken 不能为空")
    private String accessToken;
}
