package zjx.freelancer.petcare.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.GetOssPresignedUrlRequest;
import zjx.freelancer.petcare.service.OssSignUrlService;

/**
 * @author zhujianxin04
 * @date 2024/9/13 18:47
 * @description 文件上传下载
 */
@Path("/api/file")
@Slf4j
public class FileController {
    
    @Inject
    OssSignUrlService ossSignUrlService;

    @POST
    @Path("/aliyun/presignedUrl")
    @Produces(MediaType.APPLICATION_JSON)
    public ApiResponse<String> aliyunOssPresignedUrl(GetOssPresignedUrlRequest request) {
        String presignedUrl = ossSignUrlService.generatePresignedUrl(
                request.getFileName(),
                request.getContentType()
        );
        return ApiResponse.success(presignedUrl, "生成预签名URL成功");
    }
}
