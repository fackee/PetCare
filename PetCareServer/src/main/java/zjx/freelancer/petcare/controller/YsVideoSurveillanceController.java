package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.ys.YsEventBody;
import zjx.freelancer.petcare.entity.AuthorizedDevice;
import zjx.freelancer.petcare.filter.UserContext;
import zjx.freelancer.petcare.service.VideoSurveillanceService;

/**
 * 视频监控控制器
 * 处理监控设备的webhook事件和API请求
 */
@Path("/api/video-surveillance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class YsVideoSurveillanceController {

    @Inject
    VideoSurveillanceService videoSurveillanceService;



    @GET
    @Path("/devices")
    @RolesAllowed("user")
    public ApiResponse<List<AuthorizedDevice>> getDeviceList(){
        try {
            return ApiResponse.success(AuthorizedDevice.findByUserIdentity(UserContext.getCurrentUserIdentity()));
        } catch (Exception e) {
            log.error("Error getting device list: {}", e.getMessage(), e);
            return ApiResponse.success("内部服务器错误: " + e.getMessage());
        }
    }

    @GET
    @Path("/auth/ys/traceability")
    @RolesAllowed("user")
    public ApiResponse<String> ysTraceability(){
        try {
            return ApiResponse.success(videoSurveillanceService.genTraceability(),"生成链路ID成功");
        } catch (Exception e) {
            log.error("Error processing ys auth callback: {}", e.getMessage(), e);
            return ApiResponse.success("内部服务器错误: " + e.getMessage());
        }
    }

    /**
     * 萤石云授权码
     * 接收授权码和追踪信息
     * @param authCode 授权码
     * @param traceability 追踪标识
     * @return 授权回调处理结果
     */
    @GET
    @Path("/auth/ys/code/callback")
    public ApiResponse<String> ysAuthCodeCallback(
            @QueryParam("auth_code") String authCode,
            @QueryParam("traceability") String traceability,
            @QueryParam("opt_type") String optType,
            @QueryParam("deviceTrustId") String deviceTrustId,
            @QueryParam("deviceSerials") String deviceSerials,
            @QueryParam("state") String state,
            @QueryParam("username") String username) {
        try {
            log.info("Received ys auth callback - auth_code: {}, traceability: {}", authCode, traceability);
            
            // 验证必要参数
            if (StringUtils.isNotEmpty(authCode)) {
                String result = videoSurveillanceService.processAuthCodeCallback(authCode,traceability);
                log.info("processAuthCodeCallback: {}", result);
                return ApiResponse.success("processAuthCodeCallback: " + result);
            }
            if("device_authorize".equals(optType)){
                videoSurveillanceService.processAuthDeviceCallback(optType,deviceSerials,deviceTrustId,traceability);
                return ApiResponse.success("processAuthDeviceCallback Success");
            }
            // 处理授权回调
            return ApiResponse.success("未知的授权请求");
        } catch (Exception e) {
            log.error("Error processing ys auth callback: {}", e.getMessage(), e);
            return ApiResponse.success("内部服务器错误: " + e.getMessage());
        }
    }


    /**
     * 萤石云事件回调
     * 接收事件回调
     * @return 授权回调处理结果
     */
    @GET
    @Path("/ys/event/callback")
    public ApiResponse<String> ysEventCallback(@HeaderParam("type") String type,
                                               @HeaderParam("deviceId") String deviceSerial,
                                               @HeaderParam("channelNo") String channelNo,
                                               @HeaderParam("messageId") String messageId,
                                               @Valid YsEventBody ysEventBody) {
        try {
            log.info("Received ys event callback - type: {}, deviceSerial: {}, channelNo: {}, messageId: {}", type, deviceSerial, channelNo, messageId);
            return ApiResponse.success("ysEventCallback Success");
        } catch (Exception e) {
            log.error("Error processing ys auth callback: {}", e.getMessage(), e);
            return ApiResponse.success("内部服务器错误: " + e.getMessage());
        }
    }
}
