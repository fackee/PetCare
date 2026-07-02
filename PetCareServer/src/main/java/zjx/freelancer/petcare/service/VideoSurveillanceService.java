package zjx.freelancer.petcare.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import zjx.freelancer.petcare.dto.WebhookMessage;
import zjx.freelancer.petcare.dto.ys.AuthDeviceTokenData;
import zjx.freelancer.petcare.dto.ys.AuthTokenData;
import zjx.freelancer.petcare.dto.ys.YsDeviceInfo;
import zjx.freelancer.petcare.entity.AuthorizedDevice;
import zjx.freelancer.petcare.entity.UserDevice;
import zjx.freelancer.petcare.filter.UserContext;

import java.time.LocalDateTime;

import static zjx.freelancer.petcare.utils.IdGenerator.MAX_YS_TRACEABILITY;

/**
 * 视频监控服务
 * 处理监控设备的webhook事件和AI分析
 */
@ApplicationScoped
@Slf4j
public class VideoSurveillanceService {
    
    @Inject
    YsIntegratedService ysintegratedService;


    /**
     * 生成链路ID并保存到数据库
     * @return 链路ID (trace_id)
     */
    @Transactional
    public String genTraceability(){
        final String userIdentity = UserContext.getCurrentUserIdentity();
        if(StringUtils.isEmpty(userIdentity)){
            throw new RuntimeException("用户身份不能为空");
        }
        Long maxTraceId = AuthorizedDevice.findMaxTraceId() + 1;
        if(maxTraceId > MAX_YS_TRACEABILITY){
            throw new RuntimeException("链路ID超出最大值");
        }
        // 生成唯一的链路ID
        String traceability = String.valueOf(maxTraceId);
        log.info("Generated trace_id: {} for user: {}", traceability, userIdentity);
        // 创建授权设备记录，只保存用户ID和链路ID
        AuthorizedDevice authorizedDevice = new AuthorizedDevice();
        authorizedDevice.userIdentity = userIdentity;
        authorizedDevice.traceId = traceability;
        authorizedDevice.gmtCreate = LocalDateTime.now();
        authorizedDevice.gmtModified = LocalDateTime.now();
        
        // 保存到数据库
        authorizedDevice.persist();
        
        log.info("Generated trace_id: {} for user: {}", traceability, userIdentity);
        return traceability;
    }
    
    /**
     * 处理萤石云授权回调
     * @param authCode 授权码
     * @param traceability 追踪标识
     * @return 处理结果
     */
    @Transactional
    public String processAuthCodeCallback(String authCode, String traceability) {
        try {
            log.info("Processing auth callback - auth_code: {}, traceability: {}", authCode, traceability);
            
            // 1. 调用萤石云API，使用auth_code换取access_token和refresh_token
            AuthDeviceTokenData tokenData = ysintegratedService.getAuthCodeAccessToken(authCode);
            
            if (tokenData == null) {
                log.error("Failed to get access token from Ys API");
                return "ERROR: 获取访问令牌失败";
            }

            String openId = tokenData.getOpenId();
            String deviceTrustId = tokenData.getDeviceTrustId();
            String accessToken = tokenData.getAccessToken();
            String refreshToken = tokenData.getRefreshToken();
            Long expiresIn = tokenData.getExpiresIn();
            
            log.info("Successfully obtained token - openId: {}, deviceTrustId: {}, expiresIn: {}, hasAccessToken: {}, hasRefreshToken: {}", 
                openId, deviceTrustId, expiresIn, accessToken != null, refreshToken != null);
            return "SUCCESS: Auth callback processed, openId: " + openId;
            
        } catch (Exception e) {
            log.error("Error processing auth callback: {}", e.getMessage(), e);
            return "ERROR: " + e.getMessage();
        }
    }


    /**
     * 处理萤石云设备授权回调
     * @param optType 操作类型
     * @param deviceSerials 设备序列号（可能包含多个，逗号分隔）
     * @param deviceTrustId 授权用户ID
     * @param traceability 链路ID
     */
    @Transactional
    public void processAuthDeviceCallback(String optType, String deviceSerials, String deviceTrustId, String traceability) {
        try {
            log.info("Processing auth device callback - opt_type: {}, device_serials: {}, device_trust_id: {}, traceability: {}", 
                optType, deviceSerials, deviceTrustId, traceability);
            // 验证链路ID
            if (StringUtils.isEmpty(traceability) || StringUtils.isEmpty(deviceSerials)) {
                log.error("Traceability is empty or device_serials is empty");
                throw new RuntimeException("链路ID不能为空或设备序列号不能为空");
            }
            String[] deviceSerialsArray = deviceSerials.split(",");
            if(deviceSerialsArray.length != 1){
                log.error("device_serials must be a single device serial");
                throw new RuntimeException("设备序列号必须是一个");
            }
            String deviceSerialAndChannel = deviceSerialsArray[0].trim();
            String deviceSerial = deviceSerialAndChannel;
            String channel = "1";
            if(deviceSerialAndChannel.contains(":")){
                String[] deviceSerialAndChannelArray = deviceSerialAndChannel.split(":");
                deviceSerial = deviceSerialAndChannelArray[0];
                channel = deviceSerialAndChannelArray[1];
            }
            // 根据链路ID查询授权设备记录
            AuthorizedDevice authorizedDevice = AuthorizedDevice.findByTraceId(traceability);
            if (authorizedDevice == null) {
                log.error("Authorized device not found for trace_id: {}", traceability);
                throw new RuntimeException("未找到对应的授权记录");
            }
            
            // 如果操作类型是设备授权
            if ("device_authorize".equals(optType)) {
                // 更新设备授权ID
                authorizedDevice.deviceTrustId = deviceTrustId;
                authorizedDevice.deviceSerial = deviceSerial;
                authorizedDevice.channelNo = Integer.parseInt(channel);
                
                AuthTokenData ysAuthTokenResponse = ysintegratedService.getAppClientAccessToken();
                String accessToken = ysAuthTokenResponse.getAccessToken();
                // 获取设备信息
                YsDeviceInfo deviceInfo = ysintegratedService.getDeviceInfo(accessToken, deviceSerial);
                authorizedDevice.deviceName = deviceInfo.getDeviceName();
                authorizedDevice.channelNo = deviceInfo.getChannelNo();
                authorizedDevice.deviceBrand = "萤石云"; // 萤石云设备
                AuthorizedDevice.persist(authorizedDevice);
                log.info("Successfully updated authorized device - trace_id: {}, device_serial: {}, device_trust_id: {}", 
                    traceability, authorizedDevice.deviceSerial, deviceTrustId);
            } 
            
        } catch (Exception e) {
            log.error("Error processing auth device callback: {}", e.getMessage(), e);
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 处理监控设备webhook事件
     * @param webhookMessage webhook消息
     * @return 处理结果
     */
    @Transactional
    public String processWebhookEvent(WebhookMessage webhookMessage) {
        //todo
        return "";
    }
}
