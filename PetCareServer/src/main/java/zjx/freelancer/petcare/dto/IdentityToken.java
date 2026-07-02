package zjx.freelancer.petcare.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 苹果身份Token解析结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class IdentityToken {

    private Claim claim;

    private Header header;


    @Data
    @ToString
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Claim{
        private String iss;

        private String aud;

        private Long exp;

        private Long iat;

        private String sub;

        private String email;

        @JsonAlias("email_verified")
        private Boolean emailVerified;

        @JsonAlias("c_hash")
        private String cHash;

        @JsonAlias("auth_time")
        private Long authTime;

        @JsonAlias("nonce_supported")
        private Boolean nonceSupported;
    }

    @Data
    @ToString
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header {

        private String kid;

        private String alg;

    }

}
