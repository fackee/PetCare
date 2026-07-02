package zjx.freelancer.petcare.dto.ys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 萤石云授权令牌响应DTO
 */
@Data
public class AuthDeviceTokenData {
    
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expires_in")
    private Long expiresIn;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("openId")
    private String openId;

    @JsonProperty("device_trust_id")
    private String deviceTrustId;

    @JsonProperty("scope")
    private String scope;
}

