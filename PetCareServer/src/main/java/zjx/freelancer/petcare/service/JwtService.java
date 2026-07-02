package zjx.freelancer.petcare.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import zjx.freelancer.petcare.entity.User;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * JWT服务类
 * 负责JWT token的生成和验证
 * 基于Quarkus官方JWT最佳实践重构
 */
@ApplicationScoped
public class JwtService {

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String jwtIssuer;
    
    @ConfigProperty(name = "jwt.expiration", defaultValue = "86400") // 24小时
    Long jwtExpiration;

    /**
     * 生成JWT token
     * @param user 用户信息
     * @return JWT token字符串
     */
    public String generateToken(User user) {
        Set<String> groups = new HashSet<>();
        groups.add("user");

        return Jwt.issuer(jwtIssuer)
                .subject(user.userIdentity)
                .upn(user.email)
                .groups(groups)
                .claim("userId", user.id)
                .expiresAt(Instant.now().plus(Duration.ofSeconds(jwtExpiration)))
                .sign();
    }
}
