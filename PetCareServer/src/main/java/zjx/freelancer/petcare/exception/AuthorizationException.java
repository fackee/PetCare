package zjx.freelancer.petcare.exception;

/**
 * 授权异常
 */
public class AuthorizationException extends BusinessException {
    
    public AuthorizationException(String message) {
        super(message, "AUTHORIZATION_ERROR");
    }
    
    public AuthorizationException() {
        super("权限不足", "AUTHORIZATION_ERROR");
    }
}
