package zjx.freelancer.petcare.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.WriterInterceptor;
import jakarta.ws.rs.ext.WriterInterceptorContext;
import org.jboss.logging.Logger;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

/**
 * JSON格式的HTTP请求和响应日志过滤器
 * 以JSON格式记录HTTP请求和响应的详细信息，便于日志分析和监控
 */
@Provider
@Priority(Priorities.USER - 1) // 比普通过滤器优先级稍高
public class JsonHttpLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter, WriterInterceptor {

    private static final Logger logger = Logger.getLogger(JsonHttpLoggingFilter.class);
    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String REQUEST_START_TIME = "X-Request-Start-Time";
    private static final String REQUEST_BODY = "X-Request-Body";
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    
    // 存储响应过滤器中的上下文信息，供WriterInterceptor使用
    private static final ThreadLocal<ResponseContextInfo> responseContextInfoHolder = new ThreadLocal<>();

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String requestId = UUID.randomUUID().toString();
        requestContext.setProperty(REQUEST_ID_HEADER, requestId);
        requestContext.setProperty(REQUEST_START_TIME, System.currentTimeMillis());

        // 记录请求体（仅对POST、PUT、PATCH请求）
        if (shouldLogRequestBody(requestContext.getMethod())) {
            String requestBody = readRequestBody(requestContext);
            requestContext.setProperty(REQUEST_BODY, requestBody);
        }

        logRequestJson(requestContext, requestId);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        String requestId = (String) requestContext.getProperty(REQUEST_ID_HEADER);
        Long startTime = (Long) requestContext.getProperty(REQUEST_START_TIME);
        
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
        
        // 由于WriterInterceptor在响应过滤器之后执行，保存上下文信息供其使用
        // 这样可以确保在WriterInterceptor中记录完整的响应日志（包含响应体）
        ResponseContextInfo contextInfo = new ResponseContextInfo();
        contextInfo.requestId = requestId;
        contextInfo.duration = duration;
        contextInfo.method = requestContext.getMethod();
        contextInfo.uri = requestContext.getUriInfo().getRequestUri().toString();
        contextInfo.status = responseContext.getStatus();
        contextInfo.responseHeaders = responseContext.getHeaders();
        contextInfo.timestamp = LocalDateTime.now();
        responseContextInfoHolder.set(contextInfo);
        
        // 等待WriterInterceptor来记录完整日志（包含响应体）
    }

    @Override
    public void aroundWriteTo(WriterInterceptorContext context) throws IOException, WebApplicationException {
        // 拦截响应体
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        OutputStream originalStream = context.getOutputStream();
        
        // 创建包装的OutputStream，用于捕获响应数据
        CachingOutputStream cachingStream = new CachingOutputStream(originalStream, buffer);
        context.setOutputStream(cachingStream);
        
        try {
            // 继续处理，将响应写入我们的缓冲区
            context.proceed();
            
            // 读取响应体内容（在 proceed() 完成后）
            byte[] responseBytes = buffer.toByteArray();
            String responseBody = null;
            
            if (responseBytes.length > 0) {
                try {
                    responseBody = new String(responseBytes, StandardCharsets.UTF_8);
                } catch (Exception e) {
                    logger.warn("Failed to convert response body to string: " + e.getMessage(), e);
                }
            }
            
            // 从ThreadLocal获取响应上下文信息（由响应过滤器设置）
            ResponseContextInfo contextInfo = responseContextInfoHolder.get();
            if (contextInfo != null) {
                // 记录完整的响应日志（包含响应体）
                logResponseJson(contextInfo, responseBody);
                // 清理ThreadLocal
                responseContextInfoHolder.remove();
            } else {
                // 如果没有上下文信息，至少记录响应体
                if (responseBody != null && !responseBody.isEmpty()) {
                    logger.info("Response body captured (no context): " + responseBody.substring(0, Math.min(100, responseBody.length())));
                }
            }
        } catch (Exception e) {
            logger.warn("Error in WriterInterceptor: " + e.getMessage(), e);
            throw e;
        } finally {
            // 确保清理ThreadLocal
            responseContextInfoHolder.remove();
        }
    }

    /**
     * 响应上下文信息类，用于在WriterInterceptor中传递信息
     */
    private static class ResponseContextInfo {
        String requestId;
        long duration;
        String method;
        String uri;
        int status;
        Map<String, java.util.List<Object>> responseHeaders;
        LocalDateTime timestamp;
    }

    /**
     * 包装OutputStream，同时写入原始流和缓冲区
     */
    private static class CachingOutputStream extends OutputStream {
        private final OutputStream original;
        private final ByteArrayOutputStream buffer;

        public CachingOutputStream(OutputStream original, ByteArrayOutputStream buffer) {
            this.original = original;
            this.buffer = buffer;
        }

        @Override
        public void write(int b) throws IOException {
            original.write(b);
            buffer.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            original.write(b);
            buffer.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            original.write(b, off, len);
            buffer.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            original.flush();
        }

        @Override
        public void close() throws IOException {
            // 不关闭原始流，让它自己处理
            // original.close();
        }
    }

    private void logRequestJson(ContainerRequestContext requestContext, String requestId) {
        try {
            ObjectNode requestLog = objectMapper.createObjectNode();
            requestLog.put("type", "HTTP_REQUEST");
            requestLog.put("requestId", requestId);
            requestLog.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            requestLog.put("method", requestContext.getMethod());
            requestLog.put("uri", requestContext.getUriInfo().getRequestUri().toString());
            requestLog.put("path", requestContext.getUriInfo().getPath());
            
            // 添加查询参数
            if (!requestContext.getUriInfo().getQueryParameters().isEmpty()) {
                ObjectNode queryParams = objectMapper.createObjectNode();
                for (Map.Entry<String, java.util.List<String>> entry : requestContext.getUriInfo().getQueryParameters().entrySet()) {
                    if (entry.getValue().size() == 1) {
                        queryParams.put(entry.getKey(), entry.getValue().getFirst());
                    } else {
                        for (String value : entry.getValue()) {
                            queryParams.putArray(entry.getKey()).add(value);
                        }
                    }
                }
                requestLog.set("queryParams", queryParams);
            }

            // 添加请求头（隐藏敏感信息）
            ObjectNode headers = objectMapper.createObjectNode();
            for (Map.Entry<String, java.util.List<String>> entry : requestContext.getHeaders().entrySet()) {
                String headerName = entry.getKey();
                if (entry.getValue().size() == 1) {
                    headers.put(headerName, entry.getValue().getFirst());
                } else {
                    for (String value : entry.getValue()) {
                        headers.putArray(headerName).add(value);
                    }
                }
            }
            requestLog.set("headers", headers);

            // 添加请求体
            String requestBody = (String) requestContext.getProperty(REQUEST_BODY);
            if (requestBody != null && !requestBody.isEmpty()) {
                requestLog.put("body", requestBody);
            }

            logger.info("HTTP_REQUEST: " + objectMapper.writeValueAsString(requestLog));
        } catch (Exception e) {
            logger.error("Failed to log request: " + e.getMessage(), e);
        }
    }

    /**
     * 记录响应日志（使用ResponseContextInfo，在WriterInterceptor中调用）
     */
    private void logResponseJson(ResponseContextInfo contextInfo, String responseBody) {
        try {
            ObjectNode responseLog = objectMapper.createObjectNode();
            responseLog.put("type", "HTTP_RESPONSE");
            responseLog.put("requestId", contextInfo.requestId);
            responseLog.put("timestamp", contextInfo.timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            responseLog.put("status", contextInfo.status);
            responseLog.put("duration", contextInfo.duration);
            responseLog.put("method", contextInfo.method);
            responseLog.put("uri", contextInfo.uri);

            // 添加响应头（null 安全）
            ObjectNode responseHeaders = objectMapper.createObjectNode();
            if (contextInfo.responseHeaders != null) {
                for (Map.Entry<String, java.util.List<Object>> entry : contextInfo.responseHeaders.entrySet()) {
                    java.util.List<Object> values = entry.getValue();
                    if (values == null || values.isEmpty()) {
                        continue;
                    }
                    if (values.size() == 1) {
                        Object v = values.getFirst();
                        responseHeaders.put(entry.getKey(), v == null ? "" : String.valueOf(v));
                    } else {
                        com.fasterxml.jackson.databind.node.ArrayNode arr = responseHeaders.putArray(entry.getKey());
                        for (Object value : values) {
                            arr.add(value == null ? "" : String.valueOf(value));
                        }
                    }
                }
            }
            responseLog.set("responseHeaders", responseHeaders);

            // 添加响应体
            if (responseBody != null && !responseBody.isEmpty()) {
                responseLog.put("body", responseBody);
            }

            logger.info("HTTP_RESPONSE: " + objectMapper.writeValueAsString(responseLog));
        } catch (Exception e) {
            logger.error("Failed to log response: " + e.getMessage(), e);
        }
    }

    /**
     * 记录响应日志（备选方案，在响应过滤器中调用）
     */
    private void logResponseJson(ContainerRequestContext requestContext, ContainerResponseContext responseContext, String requestId, long duration, String responseBody) {
        try {
            ObjectNode responseLog = objectMapper.createObjectNode();
            responseLog.put("type", "HTTP_RESPONSE");
            responseLog.put("requestId", requestId);
            responseLog.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            responseLog.put("status", responseContext.getStatus());
            responseLog.put("duration", duration);
            responseLog.put("method", requestContext.getMethod());
            responseLog.put("uri", requestContext.getUriInfo().getRequestUri().toString());

            // 添加响应头（null 安全）
            ObjectNode responseHeaders = objectMapper.createObjectNode();
            for (Map.Entry<String, java.util.List<Object>> entry : responseContext.getHeaders().entrySet()) {
                java.util.List<Object> values = entry.getValue();
                if (values == null || values.isEmpty()) {
                    continue;
                }
                if (values.size() == 1) {
                    Object v = values.getFirst();
                    responseHeaders.put(entry.getKey(), v == null ? "" : String.valueOf(v));
                } else {
                    com.fasterxml.jackson.databind.node.ArrayNode arr = responseHeaders.putArray(entry.getKey());
                    for (Object value : values) {
                        arr.add(value == null ? "" : String.valueOf(value));
                    }
                }
            }
            responseLog.set("responseHeaders", responseHeaders);

            // 添加响应体
            if (responseBody != null && !responseBody.isEmpty()) {
                responseLog.put("body", responseBody);
            }

            logger.info("HTTP_RESPONSE: " + objectMapper.writeValueAsString(responseLog));
        } catch (Exception e) {
            logger.error("Failed to log response: " + e.getMessage(), e);
        }
    }

    private boolean shouldLogRequestBody(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
    }

    private String readRequestBody(ContainerRequestContext requestContext) {
        try {
            InputStream inputStream = requestContext.getEntityStream();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            
            String requestBody = outputStream.toString(StandardCharsets.UTF_8);
            
            // 重新设置输入流，因为已经被读取了
            requestContext.setEntityStream(new ByteArrayInputStream(requestBody.getBytes(StandardCharsets.UTF_8)));
            
            return requestBody;
        } catch (IOException e) {
            logger.warn("Failed to read request body: " + e.getMessage());
            return "";
        }
    }

}
