package zjx.freelancer.petcare.service;

import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.config.OssConfig;

import java.net.URL;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云OSS文件上传服务
 */
@Slf4j
@ApplicationScoped
public class OssSignUrlService {

    @Inject
    OSS ossClient;

    @Inject
    OssConfig ossConfig;
    
    /**
     * 生成预签名URL用于文件上传
     *
     * @param fileName  文件名
     * @param contentType 内容类型
     * @return 预签名URL
     */
    public String generatePresignedUrl(String fileName, String contentType) {
        try {
            String key = "";
            // 生成唯一文件名
            if (fileName == null || fileName.isEmpty()) {
                fileName = UUID.randomUUID().toString().replaceAll("-", "");
            }
            key += fileName;
            
            // 设置过期时间为1小时
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000L);
            
            // 创建请求对象
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(ossConfig.getBucketName(), key, HttpMethod.PUT);
            // 设置过期时间
            request.setExpiration(expiration);
            // 设置内容类型
            if (contentType != null && !contentType.isEmpty()) {
                request.setContentType(contentType);
            }
            
            // 生成预签名URL
            URL url = ossClient.generatePresignedUrl(request);
            
            // 确保URL使用HTTPS协议
            String urlStr = url.toString();
            if (urlStr.startsWith("http://")) {
                urlStr = urlStr.replace("http://", "https://");
            }
            
            log.info("生成预签名URL成功: {}", urlStr);
            return urlStr;
        } catch (Exception e) {
            log.error("生成预签名URL失败", e);
            throw new RuntimeException("生成预签名URL失败", e);
        }
    }
    
    /**
     * 获取文件访问URL
     *
     * @param objectKey 对象键
     * @return 文件访问URL
     */
    public String getFileUrl(String objectKey) {
        return ossConfig.getUrlPrefix() + objectKey;
    }
} 