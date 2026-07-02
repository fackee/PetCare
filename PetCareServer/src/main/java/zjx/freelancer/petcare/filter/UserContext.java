package zjx.freelancer.petcare.filter;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前请求的用户信息
 */
public class UserContext {
    
    private static final ThreadLocal<UserInfo> USER_CONTEXT = new ThreadLocal<>();
    
    /**
     * 设置当前用户信息
     * @param userInfo 用户信息
     */
    public static void setCurrentUser(UserInfo userInfo) {
        USER_CONTEXT.set(userInfo);
    }
    
    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    public static UserInfo getCurrentUser() {
        return USER_CONTEXT.get();
    }
    
    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        UserInfo userInfo = getCurrentUser();
        return userInfo != null ? userInfo.getUserId() : null;
    }
    
    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    public static String getCurrentUserIdentity() {
        UserInfo userInfo = getCurrentUser();
        return userInfo != null ? userInfo.getUserIdentity() : null;
    }
    
    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_CONTEXT.remove();
    }
    
    /**
     * 用户信息内部类
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserInfo {
        private Long userId;
        private String userIdentity;
        private String username;
    }
}
