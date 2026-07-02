package zjx.freelancer.petcare.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import zjx.freelancer.petcare.dto.ApiResponse;

/**
 * 全局异常处理器
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {
    
    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof BusinessException businessException) {
            ApiResponse<Object> response = ApiResponse.error(
                businessException.getMessage(), 
                businessException.getCode()
            );
            return Response.status(Response.Status.OK).entity(response).build();
        }
        
        // 处理其他异常
        ApiResponse<Object> response = ApiResponse.error(
            "系统内部错误: " + exception.getMessage(), 
            "INTERNAL_ERROR"
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
    }
}
