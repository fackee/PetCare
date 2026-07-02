package zjx.freelancer.petcare.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class OssConfig {

    @ConfigProperty(name = "aliyun.oss.endpoint")
    String endpoint;

    @ConfigProperty(name = "aliyun.oss.accessKeyId")
    String accessKeyId;

    @ConfigProperty(name = "aliyun.oss.accessKeySecret")
    String accessKeySecret;

    @ConfigProperty(name = "aliyun.oss.bucketName")
    String bucketName;

    @ConfigProperty(name = "aliyun.oss.urlPrefix")
    String urlPrefix;

    @Produces
    @Startup
    @ApplicationScoped
    public OSS ossClient() {
        return new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }

    public String getBucketName() {
        return bucketName;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }
} 