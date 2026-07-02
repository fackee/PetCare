package zjx.freelancer.petcare.filter;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * 用户上下文清理过滤器
 * 在响应完成后清理ThreadLocal，避免内存泄漏
 */
@Provider
@Priority(Priorities.USER)
public class UserContextCleanupFilter implements ContainerResponseFilter {
    
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        // 清理ThreadLocal中的用户信息
        UserContext.clear();
    }
}
