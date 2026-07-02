package zjx.freelancer.petcare.exception;

/**
 * 资源未找到异常
 */
public class NotFoundException extends BusinessException {
    
    public NotFoundException(String message) {
        super(message, "NOT_FOUND");
    }
    
    public NotFoundException(String resource, String identifier) {
        super(String.format("%s不存在: %s", resource, identifier), "NOT_FOUND");
    }
}
