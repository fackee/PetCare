package zjx.freelancer.petcare.service;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dypnsapi.model.v20170525.GetMobileRequest;
import com.aliyuncs.dypnsapi.model.v20170525.GetMobileResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 阿里云号码认证服务 - 一键登录
 * 使用 GetMobile API 通过 accessToken 换取手机号
 */
@ApplicationScoped
public class AliyunAuthService {

    private static final Logger log = LoggerFactory.getLogger(AliyunAuthService.class);

    @ConfigProperty(name = "aliyun.dypnsapi.region", defaultValue = "cn-hangzhou")
    String region;

    @ConfigProperty(name = "aliyun.dypnsapi.access-key-id", defaultValue = "")
    String accessKeyId;

    @ConfigProperty(name = "aliyun.dypnsapi.access-key-secret", defaultValue = "")
    String accessKeySecret;

    private volatile IAcsClient client;

    private IAcsClient getClient() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    DefaultProfile profile = DefaultProfile.getProfile(region, accessKeyId, accessKeySecret);
                    client = new DefaultAcsClient(profile);
                }
            }
        }
        return client;
    }

    /**
     * 通过阿里云 accessToken 换取手机号
     *
     * @param accessToken 客户端 SDK 获取的登录 Token（中国移动 2 分钟、中国联通 30 分钟、中国电信 10 分钟有效，仅可用一次）
     * @return 11 位明文手机号，失败返回 null
     */
    public String getMobileByAccessToken(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            log.warn("AliyunAuth: accessToken is empty");
            return null;
        }
        try {
            GetMobileRequest request = new GetMobileRequest();
            request.setAccessToken(accessToken);

            GetMobileResponse response = getClient().getAcsResponse(request);

            if ("OK".equals(response.getCode()) && response.getGetMobileResultDTO() != null) {
                String mobile = response.getGetMobileResultDTO().getMobile();
                if (mobile != null && !mobile.isBlank()) {
                    return mobile;
                }
            }
            log.warn("AliyunAuth GetMobile failed: code={}, message={}", response.getCode(), response.getMessage());
            return null;
        } catch (ClientException e) {
            log.error("AliyunAuth GetMobile error: errCode={}, errMsg={}", e.getErrCode(), e.getErrMsg(), e);
            return null;
        }
    }
}
