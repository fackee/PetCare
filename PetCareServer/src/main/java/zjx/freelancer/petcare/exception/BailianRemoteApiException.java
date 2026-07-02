package zjx.freelancer.petcare.exception;

public class BailianRemoteApiException extends BusinessException {
    
    public BailianRemoteApiException(String message) {
        super(message, "COZE_REMOTE_API_ERROR");
    }
    
    public BailianRemoteApiException(String message, Throwable cause) {
        super(message, "COZE_REMOTE_API_ERROR", cause);
    }
}