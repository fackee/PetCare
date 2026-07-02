package zjx.freelancer.petcare.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import zjx.freelancer.petcare.dto.AppleUserInfo;
import zjx.freelancer.petcare.entity.User;

/**
 * 用户服务类
 * 处理用户相关的业务逻辑
 */
@ApplicationScoped
public class UserService {
    
    @Inject
    AppleAuthService appleAuthService;
    
    /**
     * 通过苹果登录创建或查找用户
     * @param appleUserInfo 苹果用户信息
     * @return 用户实体
     */
    @Transactional
    public User createOrFindUserByApple(AppleUserInfo appleUserInfo) {
        // 查找现有用户
        User existingUser = User.findByUserIdentity(appleUserInfo.getAppleUserId());
        if (existingUser != null) {
            return existingUser;
        }
        
        // 创建新用户
        User newUser = new User();
        newUser.userIdentity = appleUserInfo.getAppleUserId();
        newUser.email = appleUserInfo.getEmail();
        newUser.fullName = appleUserInfo.getFullName();
        newUser.firstName = appleUserInfo.getFirstName();
        newUser.lastName = appleUserInfo.getLastName();
        newUser.persist();
        
        return newUser;
    }
    
    /**
     * 根据苹果用户ID查找用户
     * @param userIdentity 用户ID
     * @return 用户实体，如果不存在返回null
     */
    public User findByUserIdentity(String userIdentity) {
        return User.findByUserIdentity(userIdentity);
    }

    /**
     * 通过手机号创建或查找用户
     * @param phoneNumber 手机号（来自阿里云一键登录）
     * @return 用户实体
     */
    @Transactional
    public User createOrFindUserByPhone(String phoneNumber) {
        String userIdentity = "phone:" + phoneNumber;
        User existingUser = User.findByUserIdentity(userIdentity);
        if (existingUser != null) {
            return existingUser;
        }
        User newUser = new User();
        newUser.userIdentity = userIdentity;
        newUser.fullName = phoneNumber;
        newUser.persist();
        return newUser;
    }
}
