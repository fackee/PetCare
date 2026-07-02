package zjx.freelancer.petcare.exception;

public class LLMRemoteException extends BusinessException {
    
    public LLMRemoteException(String message) {
        super(message, "LLM_REMOTE_API_ERROR");
    }
    
    public LLMRemoteException(String message, Throwable cause) {
        super(message, "LLM_REMOTE_API_ERROR", cause);
    }
}