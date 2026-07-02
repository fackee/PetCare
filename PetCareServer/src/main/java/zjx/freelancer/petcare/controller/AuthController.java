package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.AppleAuthRequest;
import zjx.freelancer.petcare.dto.AuthResponse;
import zjx.freelancer.petcare.dto.PetRegistrationRequest;
import zjx.freelancer.petcare.dto.PhoneLoginRequest;
import zjx.freelancer.petcare.dto.PhoneRegisterRequest;
import zjx.freelancer.petcare.service.AuthService;


/**
 * 认证控制器 - 支持 Apple 登录与阿里云一键登录
 * 处理iOS苹果登录和用户注册
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthController {
    
    @Inject
    AuthService authService;
    
    /**
     * iOS苹果登录注册
     * @param petRequest 宠物注册信息
     * @return 认证响应
     */
    @POST
    @Path("/apple/register")
    public ApiResponse<AuthResponse> appleLoginRegister(@Valid PetRegistrationRequest petRequest) {
        AuthResponse response = authService.handleAppleLoginRegister(petRequest);
        return ApiResponse.success(response, "iOS苹果登录注册成功");
    }
    
    /**
     * iOS苹果登录（已注册用户）
     * @param authRequest 苹果登录请求
     * @return 认证响应
     */
    @POST
    @Path("/apple/login")
    public ApiResponse<AuthResponse> appleLogin(@Valid AppleAuthRequest authRequest) {
        AuthResponse response = authService.handleAppleLogin(authRequest);
        return ApiResponse.success(response, "iOS苹果登录成功");
    }
    
    /**
     * 刷新token
     * @param refreshToken 刷新token
     * @return 新的认证响应
     */
    @POST
    @Path("/refresh")
    @RolesAllowed("User")
    public ApiResponse<AuthResponse> refreshToken(@QueryParam("refresh_token") String refreshToken) {
        return ApiResponse.success(authService.refreshToken(), "刷新token成功");
    }

    /**
     * 阿里云一键登录（已注册用户）
     * POST /api/auth/phone/login
     * 请求: { "accessToken": "阿里云 SDK 返回的 token" }
     */
    @POST
    @Path("/phone/login")
    public ApiResponse<AuthResponse> phoneLogin(@Valid PhoneLoginRequest request) {
        AuthResponse response = authService.handlePhoneLogin(request);
        return ApiResponse.success(response, "一键登录成功");
    }

    /**
     * 阿里云一键注册（新用户，携带宠物信息）
     * POST /api/auth/phone/register
     * 请求: { "accessToken": "...", "petType": "DOG", "petName": "小白", ... }
     */
    @POST
    @Path("/phone/register")
    public ApiResponse<AuthResponse> phoneRegister(@Valid PhoneRegisterRequest request) {
        AuthResponse response = authService.handlePhoneRegister(request);
        return ApiResponse.success(response, "一键注册成功");
    }
}
