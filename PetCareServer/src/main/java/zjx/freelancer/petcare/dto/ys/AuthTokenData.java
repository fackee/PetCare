package zjx.freelancer.petcare.dto.ys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 萤石云授权令牌响应DTO
 */
@Data
public class AuthTokenData {
    
    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("expireTime")
    private String expireTime;
}

