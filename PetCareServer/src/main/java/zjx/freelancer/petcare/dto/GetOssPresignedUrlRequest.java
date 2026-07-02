package zjx.freelancer.petcare.dto;


import lombok.Data;
import lombok.ToString;

/**
 * 获取OSS预签名URL请求
 */
@Data
@ToString
public class GetOssPresignedUrlRequest {
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 内容类型
     */
    private String contentType;
} 