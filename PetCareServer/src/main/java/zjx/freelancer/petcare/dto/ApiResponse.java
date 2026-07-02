package zjx.freelancer.petcare.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 统一的API响应格式
 * @param <T> 响应数据类型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private boolean success;
    private String message;
    private T data;
    private String code;
    
    public ApiResponse() {}
    
    public ApiResponse(boolean success, String message, T data, String code) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.code = code;
    }
    
    /**
     * 成功响应
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "操作成功", data, "200");
    }
    
    /**
     * 成功响应（带消息）
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, "200");
    }
    
    /**
     * 成功响应（仅消息）
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null, "200");
    }
    
    /**
     * 失败响应
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, "500");
    }
    
    /**
     * 失败响应（带错误码）
     */
    public static <T> ApiResponse<T> error(String message, String code) {
        return new ApiResponse<>(false, message, null, code);
    }
    
    /**
     * 失败响应（带数据）
     */
    public static <T> ApiResponse<T> error(String message, T data, String code) {
        return new ApiResponse<>(false, message, data, code);
    }
    
    /**
     * 警告响应
     */
    public static <T> ApiResponse<T> warning(String message) {
        return new ApiResponse<>(false, message, null, "400");
    }
    
    /**
     * 警告响应（带数据）
     */
    public static <T> ApiResponse<T> warning(String message, T data) {
        return new ApiResponse<>(false, message, data, "400");
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
}
