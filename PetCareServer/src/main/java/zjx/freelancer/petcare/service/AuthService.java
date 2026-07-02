package zjx.freelancer.petcare.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import zjx.freelancer.petcare.dto.*;
import zjx.freelancer.petcare.entity.User;
import zjx.freelancer.petcare.exception.BusinessException;
import zjx.freelancer.petcare.filter.UserContext;

/**
 * iOS苹果登录认证服务类
 * 处理iOS苹果登录认证相关的业务逻辑
 */
@ApplicationScoped
public class AuthService {
    
    @Inject
    AppleAuthService appleAuthService;

    @Inject
    AliyunAuthService aliyunAuthService;
    
    @Inject
    JwtService jwtService;
    
    @Inject
    UserService userService;
    
    @Inject
    PetService petService;
    
    /**
     * 处理苹果登录注册
     * @param petRequest 宠物注册请求
     * @return 认证响应
     */
    @Transactional
    public AuthResponse handleAppleLoginRegister(PetRegistrationRequest petRequest) {
        // 1. 验证苹果登录信息
        AppleUserInfo appleUserInfo = appleAuthService.verifyAppleToken(petRequest);
        
        // 2. 创建或查找用户
        User user = userService.createOrFindUserByApple(appleUserInfo);
        
        // 3. 创建宠物信息
        petService.createPetForUser(user, petRequest);
        
        // 4. 生成JWT token
        String accessToken = jwtService.generateToken(user);
        
        // 5. 构建响应
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(accessToken);
        response.setExpiresIn(86400L); // 24小时
        response.setUserId(user.id);
        response.setMessage("注册成功");
        
        return response;
    }

    public AuthResponse refreshToken(){
        User user = userService.findByUserIdentity(UserContext.getCurrentUserIdentity());
        // 4. 生成JWT token
        String accessToken = jwtService.generateToken(user);

        // 5. 构建响应
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(accessToken);
        response.setExpiresIn(86400L); // 24小时
        response.setUserId(user.id);
        response.setMessage("注册成功");
        return response;
    }
    
    /**
     * 处理苹果登录
     * @param authRequest 苹果登录请求
     * @return 认证响应
     */
    public AuthResponse handleAppleLogin(AppleAuthRequest authRequest) {
        // 1. 验证苹果登录信息
        AppleUserInfo appleUserInfo = appleAuthService.verifyAppleToken(authRequest);
        
        // 2. 查找用户
        User user = userService.findByUserIdentity(appleUserInfo.getAppleUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在，请先注册");
        }
        
        // 3. 生成JWT token
        String accessToken = jwtService.generateToken(user);
        
        // 4. 构建响应
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(accessToken);
        response.setExpiresIn(86400L); // 24小时
        response.setUserId(user.id);
        response.setMessage("登录成功");
        
        return response;
    }

    /**
     * 处理阿里云一键登录（已注册用户）
     */
    public AuthResponse handlePhoneLogin(PhoneLoginRequest request) {
        String phoneNumber = aliyunAuthService.getMobileByAccessToken(request.getAccessToken());
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new BusinessException("无效的 accessToken，无法获取手机号", "INVALID_ACCESS_TOKEN");
        }
        String userIdentity = "phone:" + phoneNumber;
        User user = userService.findByUserIdentity(userIdentity);
        if (user == null) {
            throw new BusinessException("用户不存在，请先注册", "USER_NOT_FOUND");
        }
        String accessToken = jwtService.generateToken(user);
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(accessToken);
        response.setExpiresIn(86400L);
        response.setUserId(user.id);
        response.setMessage("登录成功");
        return response;
    }

    /**
     * 处理阿里云一键注册（新用户，携带宠物信息）
     */
    @Transactional
    public AuthResponse handlePhoneRegister(PhoneRegisterRequest request) {
        String phoneNumber = aliyunAuthService.getMobileByAccessToken(request.getAccessToken());
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new BusinessException("无效的 accessToken，无法获取手机号", "INVALID_ACCESS_TOKEN");
        }
        User user = userService.createOrFindUserByPhone(phoneNumber);
        petService.createPetForUser(user, request);
        String accessToken = jwtService.generateToken(user);
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(accessToken);
        response.setExpiresIn(86400L);
        response.setUserId(user.id);
        response.setMessage("注册成功");
        return response;
    }
}
