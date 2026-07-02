package zjx.freelancer.petcare.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.fasterxml.jackson.core.type.TypeReference;

import zjx.freelancer.petcare.dto.ys.AuthDeviceTokenData;
import zjx.freelancer.petcare.dto.ys.AuthTokenData;
import zjx.freelancer.petcare.dto.ys.YsCaptureData;
import zjx.freelancer.petcare.dto.ys.YsDeviceInfo;
import zjx.freelancer.petcare.dto.ys.YsResponse;
import zjx.freelancer.petcare.dto.ys.YsStreamData;
import zjx.freelancer.petcare.utils.JsonUtils;
import zjx.freelancer.petcare.utils.TokenCache;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 萤石云授权服务
 * 处理萤石云授权相关的业务逻辑
 */
@ApplicationScoped
@Slf4j
public class YsIntegratedService {


    OkHttpClient okHttpClient;

    @ConfigProperty(name = "ys.app.url")
    String ysApiUrl;

    @ConfigProperty(name = "ys.app.app_key")
    String appKey;

    @ConfigProperty(name = "ys.app.app_secret")
    String appSecret;
    
    @ConfigProperty(name = "ys.app.client_id")
    String clientId;

    // 缓存key常量
    private static final String APP_CLIENT_TOKEN_CACHE_KEY = "ys_app_client_access_token";

    @PostConstruct
    public void init() {
        okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .dispatcher(new okhttp3.Dispatcher(Executors.newCachedThreadPool()))
            .connectionPool(new okhttp3.ConnectionPool(5, 5, TimeUnit.MINUTES))
            .build();
    }



    /**
     * 获取应用客户端访问令牌（带缓存）
     * 先从缓存获取，如果不存在或已过期，则从API获取并更新缓存
     */
    public AuthTokenData getAppClientAccessToken() {
        // 先从缓存获取
        TokenCache.CachedToken cached = TokenCache.get(APP_CLIENT_TOKEN_CACHE_KEY);
        if (cached != null && !cached.isExpired()) {
            log.debug("Using cached app client access token, remaining time: {} ms", cached.getRemainingTime());
            // 构造响应对象
            AuthTokenData response = new AuthTokenData();
            response.setAccessToken(cached.getToken());
            return response;
        }
        return fetchAppClientAccessTokenFromApi();
    }
    
    /**
     * 从API获取应用客户端访问令牌（不经过缓存）
     */
    private AuthTokenData fetchAppClientAccessTokenFromApi() {
        try {
            FormBody.Builder formBuilder = new FormBody.Builder()
            .add("appKey", appKey)
            .add("appSecret", appSecret);
        
            RequestBody requestBody = formBuilder.build();
            Request request = new Request.Builder()
                .url(ysApiUrl + "/api/lapp/token/get")
                .post(requestBody)
                .build();
            try (Response response = okHttpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    log.info("Ys /api/lapp/token/get API response: {}", responseBody);
                    YsResponse<AuthTokenData> tokenResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<AuthTokenData>>() {});
                    if (Objects.nonNull(tokenResponse) && "200".equals(tokenResponse.getCode())) {
                        return tokenResponse.getData();
                    }
                } else {
                    log.error("HTTP request failed, code: {}", response.code());
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("Error getting app client access token: {}", e.getMessage(), e);
            return null;
        }
        return null;
    }

    /**
     * 使用授权码获取访问令牌
     * @param authCode 授权码
     * @return 授权令牌响应，包含access_token、refresh_token等信息
     */
    public AuthDeviceTokenData getAuthCodeAccessToken(String authCode) {
        try {
            AuthTokenData appClientAccessToken = getAppClientAccessToken();
            if (appClientAccessToken == null) {
                log.error("Failed to get app client access token");
                return null;
            }
            String accessToken = appClientAccessToken.getAccessToken();
            FormBody.Builder formBuilder = new FormBody.Builder()
                .add("access_token", accessToken)
                .add("auth_code", authCode);
            RequestBody requestBody = formBuilder.build();
            Request request = new Request.Builder()
                .url(ysApiUrl + "/api/lapp/trust/device/token/get")
                .post(requestBody)
                .build();
            try (Response response = okHttpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    log.info("Ys /api/lapp/trust/device/token/get API response: {}", responseBody);
                    
                    // 解析JSON响应
                    YsResponse<AuthDeviceTokenData> tokenResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<AuthDeviceTokenData>>() {});
                    
                    if (Objects.nonNull(tokenResponse)) {
                        return tokenResponse.getData();
                    }
                } else {
                    log.error("HTTP request failed, code: {}", response.code());
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("Error getting access token: {}", e.getMessage(), e);
            return null;
        }
        return null;
    }
    
    /**
     * 刷新访问令牌
     * @param refreshToken 刷新令牌
     * @param openId 授权用户的openId
     * @return 授权令牌响应，包含新的access_token、refresh_token等信息
     */
    public AuthDeviceTokenData refreshAuthCodeAccessToken(String refreshToken, String openId) {
        try {
            AuthTokenData appClientAccessToken = getAppClientAccessToken();
            if (appClientAccessToken == null) {
                log.error("Failed to get app client access token");
                return null;
            }
            String accessToken = appClientAccessToken.getAccessToken();
            // 构建GET请求，参数放在URL中
            String url = ysApiUrl + "/oauth/token/refreshToken?refresh_token=" + refreshToken 
                + "&client_id=" + clientId 
                + "&open_id=" + openId 
                + "&grant_type=refresh_token&access_token=" + accessToken;
            Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
            
            try (Response response = okHttpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : null;
                
                if (response.isSuccessful() && responseBody != null) {
                    log.info("Ys refresh token API response: {}", responseBody);
                    
                    // 解析JSON响应
                    YsResponse<AuthDeviceTokenData> tokenResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<AuthDeviceTokenData>>() {});
                    
                    if ("200".equals(tokenResponse.getCode())) {
                        log.info("Successfully refreshed access token, openId: {}", 
                            tokenResponse.getData() != null ? tokenResponse.getData().getOpenId() : null
                        );
                        return tokenResponse.getData();
                    } else {
                        log.error("Failed to refresh access token, code: {}, msg: {}", 
                            tokenResponse.getCode(), tokenResponse.getMsg());
                        return null;
                    }
                } else {
                    log.error("HTTP request failed, code: {}, body: {}", 
                        response.code(), responseBody != null ? responseBody : "No response body");
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("Error refreshing access token: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取设备信息
     * @param userAccessToken 设备托管授权的access_token（用户授权后获得的token）
     * @param deviceSerial 设备序列号
     * @return 设备信息响应，包含设备信息
     */
    public YsDeviceInfo getDeviceInfo(String userAccessToken, String deviceSerial) {
        try {
            // 构建POST请求，使用application/x-www-form-urlencoded格式
            FormBody.Builder formBuilder = new FormBody.Builder()
                .add("accessToken", userAccessToken)
                .add("deviceSerial", deviceSerial);
            
            RequestBody requestBody = formBuilder.build();
            Request request = new Request.Builder()
                .url(ysApiUrl + "/api/lapp/device/info")
                .post(requestBody)
                .build();
            
            try (Response response = okHttpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : null;
                
                if (response.isSuccessful() && responseBody != null) {
                    log.info("Ys device info API response: {}", responseBody);
                    
                    // 解析JSON响应
                    YsResponse<YsDeviceInfo> deviceInfoResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<YsDeviceInfo>>() {});
                    
                    if (Objects.nonNull(deviceInfoResponse) && "200".equals(deviceInfoResponse.getCode())) {
                        return deviceInfoResponse.getData();
                    } 
                    throw new RuntimeException("Failed to get device info, code: " + deviceInfoResponse.getCode() + ", msg: " + deviceInfoResponse.getMessage());
                } 
                throw new RuntimeException("HTTP request failed, code: " + response.code() + ", body: " + responseBody != null ? responseBody : "No response body");
            }
        } catch (Exception e) {
            log.error("Error getting device info: {}", e.getMessage(), e);
            throw new RuntimeException("Error getting device info: " + e.getMessage(), e);
        }
    }

    public YsStreamData createRTMPStream(String userAccessToken, String deviceSerial){
        // 关闭加密
        encrypt(userAccessToken, deviceSerial);
        Date now = new Date();
        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("startTime", DateFormatUtils.format(now, "yyyy-MM-dd HH:mm:ss"))
                .add("endTime", DateFormatUtils.format(DateUtils.addDays(now,7), "yyyy-MM-dd HH:mm:ss"));

        RequestBody requestBody = formBuilder.build();
        Request request = new Request.Builder()
                .url(ysApiUrl + "/api/service/media/streammanage/stream")
                .addHeader("accessToken", userAccessToken)
                .addHeader("deviceSerial", deviceSerial)
                .post(requestBody)
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (response.isSuccessful() && responseBody != null) {
                log.info("Ys createRTMPStream response: {}", responseBody);

                // 解析JSON响应
                YsResponse<YsStreamData> streamResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<YsStreamData>>() {});

                if (Objects.isNull(streamResponse) || Objects.isNull(streamResponse.getMeta()) || streamResponse.getMeta().getCode() != 200) {
                    throw new RuntimeException(streamResponse.getMeta().getMessage());
                }
                Long streamId = streamResponse.getData().getStreamId();
                String streamAddress = getRTMPStreamAddress(userAccessToken, streamId);
                YsStreamData ysStreamData = new YsStreamData();
                ysStreamData.setStreamId(streamId);
                ysStreamData.setAddress(streamAddress);
                return ysStreamData;
            } else {
                throw new RuntimeException("HTTP request failed, code: " + response.code() + ", body: " + responseBody != null ? responseBody : "No response body");
            }
        }catch (Exception e){
            throw new RuntimeException("Error creating RTMP stream: " + e.getMessage(), e);
        }
    }

    public void encrypt(String userAccessToken, String deviceSerial){

        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("accessToken", userAccessToken)
                .add("deviceSerial",deviceSerial);

        Request request = new Request.Builder()
                .url(ysApiUrl + "/api/lapp/device/encrypt/off")
                .post(formBuilder.build())
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (response.isSuccessful() && responseBody != null) {
                log.info("Ys getRTMPStreamAddress response: {}", responseBody);

                // 解析JSON响应
                YsResponse<Void> res = JsonUtils.fromJson(responseBody, new TypeReference<>() {});

                if (Objects.isNull(res) || !"200".equals(res.getCode())) {
                    throw new RuntimeException(res.getMsg());
                }
            } else {
                throw new RuntimeException(responseBody);
            }
        }catch (Exception e){
            throw new RuntimeException("Error getting RTMP stream address: " + e.getMessage(), e);
        }
    }


    public String getRTMPStreamAddress(String userAccessToken, Long streamId){
        Request request = new Request.Builder()
                .url(ysApiUrl + "/api/service/media/streammanage/stream/address?streamId=" + streamId.toString() + "&protocol=2")
                .addHeader("accessToken", userAccessToken)
                .get()
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (response.isSuccessful() && responseBody != null) {
                log.info("Ys getRTMPStreamAddress response: {}", responseBody);

                // 解析JSON响应
                YsResponse<YsStreamData> streamAddressResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<YsStreamData>>() {});

                if (Objects.isNull(streamAddressResponse) || Objects.isNull(streamAddressResponse.getMeta()) || streamAddressResponse.getMeta().getCode() != 200) {
                    throw new RuntimeException(streamAddressResponse.getMeta().getMessage());
                }
                return streamAddressResponse.getData().getAddress();  // 返回streamAddress
            } else {
                throw new RuntimeException("HTTP request failed, code: " + response.code() + ", body: " + responseBody != null ? responseBody : "No response body");
            }
        }catch (Exception e){
            throw new RuntimeException("Error getting RTMP stream address: " + e.getMessage(), e);
        }
    }


    public boolean subscribeDeviceEvent(String userAccessToken, String deviceSerial){
        // 构建POST请求，使用application/x-www-form-urlencoded格式
        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("accessToken", userAccessToken)
                .add("deviceSerial", deviceSerial)
                .add("method", "POST");

        RequestBody requestBody = formBuilder.build();
        Request request = new Request.Builder()
                .url(ysApiUrl + "/api/lapp/trust/device/list")
                .post(requestBody)
                .build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : null;

            if (response.isSuccessful() && responseBody != null) {
                log.info("Ys subscribeEvent response: {}", responseBody);

                // 解析JSON响应
                YsResponse<List<YsDeviceInfo>> deviceListResponse = JsonUtils.fromJson(responseBody, new TypeReference<YsResponse<List<YsDeviceInfo>>>() {});

                if (Objects.nonNull(deviceListResponse) && "200".equals(deviceListResponse.getCode())) {
                    return true;
                } else {
                    log.error("Failed to subscribe event, code: {}, msg: {}",
                            deviceListResponse.getCode(), deviceListResponse.getMessage());
                    return false;
                }
            } else {
                log.error("HTTP request failed, code: {}, body: {}",
                        response.code(), responseBody != null ? responseBody : "No response body");
                return false;
            }
        }catch (Exception e){
            log.error("Error subscribing event: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 设备抓拍接口
     * 调用萤石云设备抓拍接口获取实时图片
     * 
     * @param accessToken 授权token
     * @param deviceSerial 设备序列号
     * @param channelNo 通道号（可选，默认为1）
     * @return 抓拍图片URL，如果失败返回null
     */
    public String captureDevice(String accessToken, String deviceSerial, Integer channelNo) {
        try {
            // 构建POST请求，使用application/x-www-form-urlencoded格式
            FormBody.Builder formBuilder = new FormBody.Builder()
                    .add("accessToken", accessToken)
                    .add("deviceSerial", deviceSerial);
            
            // 如果指定了通道号，添加到请求参数
            if (channelNo != null) {
                formBuilder.add("channelNo", String.valueOf(channelNo));
            }

            RequestBody requestBody = formBuilder.build();
            Request request = new Request.Builder()
                    .url(ysApiUrl + "/api/lapp/device/capture")
                    .post(requestBody)
                    .build();

            try (Response response = okHttpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : null;

                if (response.isSuccessful() && responseBody != null) {
                    log.info("Ys capture API response: {}", responseBody);

                    // 解析JSON响应
                    YsResponse<YsCaptureData> captureResponse = JsonUtils.fromJson(responseBody, 
                            new TypeReference<YsResponse<YsCaptureData>>() {});

                    if (Objects.nonNull(captureResponse) && "200".equals(captureResponse.getCode())) {
                        YsCaptureData captureData = captureResponse.getData();
                        if (captureData != null && captureData.getPicUrl() != null) {
                            log.info("Successfully captured image for device: {}, picUrl: {}", 
                                    deviceSerial, captureData.getPicUrl());
                            return captureData.getPicUrl();
                        }
                    }
                    log.error("Failed to capture device image, code: {}, msg: {}", 
                            captureResponse != null ? captureResponse.getCode() : "null",
                            captureResponse != null ? captureResponse.getMessage() : "null");
                    return null;
                } else {
                    log.error("HTTP request failed for capture, code: {}, body: {}", 
                            response.code(), responseBody != null ? responseBody : "No response body");
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("Error capturing device image for device {}: {}", deviceSerial, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 设备抓拍接口（使用默认通道1）
     * 
     * @param accessToken 授权token
     * @param deviceSerial 设备序列号
     * @return 抓拍图片URL，如果失败返回null
     */
    public String captureDevice(String accessToken, String deviceSerial) {
        return captureDevice(accessToken, deviceSerial, 1);
    }
    
}
