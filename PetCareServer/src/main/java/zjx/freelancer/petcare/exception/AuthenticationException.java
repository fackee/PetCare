package zjx.freelancer.petcare.exception;

/**
 * 认证异常
 */
public class AuthenticationException extends BusinessException {
    
    public AuthenticationException(String message) {
        super(message, "AUTHENTICATION_ERROR");
    }
    
    public AuthenticationException() {
        super("认证失败", "AUTHENTICATION_ERROR");
    }
}
