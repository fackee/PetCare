package zjx.freelancer.petcare.filter;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.security.Principal;

/**
 * JWT认证过滤器
 * 拦截请求并验证JWT token
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
@Slf4j
public class UserIdentityFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) {
        try {
            SecurityContext securityContext = requestContext.getSecurityContext();
            if (securityContext != null && securityContext.getUserPrincipal() != null) {
                Principal principal = securityContext.getUserPrincipal();
                if (principal instanceof JsonWebToken jwt) {
                    String userId = jwt.getSubject(); // 或 jwt.getClaim("userId")
                    Long uid = Long.parseLong(jwt.getClaim("userId").toString());
                    UserContext.setCurrentUser(new UserContext.UserInfo(uid, userId, ""));
                }
            }
            // 如果未认证，UserIdContext.getUserId() 返回 null（可选处理）
        } catch (Exception e) {
            log.info("UserIdentityFilter error", e);
        }
    }
}
