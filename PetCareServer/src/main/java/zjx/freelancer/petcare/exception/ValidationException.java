package zjx.freelancer.petcare.exception;

/**
 * 数据验证异常
 */
public class ValidationException extends BusinessException {
    
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }
    
    public ValidationException(String field, String message) {
        super(String.format("字段 %s 验证失败: %s", field, message), "VALIDATION_ERROR");
    }
}
