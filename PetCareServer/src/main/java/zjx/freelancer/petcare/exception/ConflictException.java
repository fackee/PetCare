package zjx.freelancer.petcare.exception;

/**
 * 资源冲突异常
 */
public class ConflictException extends BusinessException {
    
    public ConflictException(String message) {
        super(message, "CONFLICT");
    }
    
    public ConflictException(String resource, String identifier) {
        super(String.format("%s已存在: %s", resource, identifier), "CONFLICT");
    }
}
