package zjx.freelancer.petcare.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 * @author zhujianxin04
 * @date 2024/12/19
 * @description Coze流式响应处理工具类
 */
@Slf4j
public class CozeStreamHandler {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String EVENT_PREFIX = "event:";
    private static final String DATA_PREFIX = "data:";
    private static final String DONE_EVENT = "done";
    private static final String CHAT_COMPLETED_EVENT = "conversation.chat.completed";
    private static final String CHAT_FAILED_EVENT = "conversation.chat.failed";
    private static final String MESSAGE_COMPLETED_EVENT = "conversation.message.completed";
    private static final String MESSAGE_DELTA_EVENT = "conversation.message.delta";

    /**
     * 处理流式响应，阻塞直到获取完整结果
     * @param inputStream 响应流
     * @param timeoutSeconds 超时时间（秒）
     * @return 完整的响应内容
     * @throws IOException IO异常
     * @throws TimeoutException 超时异常
     */
    public static String handleStreamResponse(InputStream inputStream, int timeoutSeconds) 
            throws IOException, TimeoutException {
        
        String result = "";
        String currentEvent = null;
        String currentData = null;
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int lineCount = 0;
            
            while ((line = reader.readLine()) != null) {
                lineCount++;
                log.debug("第{}行: {}", lineCount, line);
                
                if (line.startsWith(EVENT_PREFIX)) {
                    currentEvent = line.substring(EVENT_PREFIX.length()).trim();
                    log.debug("收到事件: {}", currentEvent);
                } else if (line.startsWith(DATA_PREFIX)) {
                    currentData = line.substring(DATA_PREFIX.length()).trim();
                    log.debug("收到数据: {}", currentData);
                    
                    // 处理数据
                    if (currentEvent != null && currentData != null) {
                        String content = processEvent(currentEvent, currentData);
                        if (content != null) {
                            result = content;
                            log.info("提取到第一个answer消息: {}", content);
                        }
                    }
                } else if (line.trim().isEmpty()) {
                    // 空行，重置当前事件和数据
                    currentEvent = null;
                    currentData = null;
                } else {
                    log.debug("未识别的行: {}", line);
                }
            }
            
            log.debug("流式响应处理完成，总共处理{}行，最终结果长度: {}", lineCount, result.length());
        }
        
        String finalResult = result.trim();
        log.info("CozeStreamHandler最终返回结果: '{}', 长度: {}", finalResult, finalResult.length());
        return finalResult;
    }

    /**
     * 处理流式响应，使用CompletableFuture异步处理
     * @param inputStream 响应流
     * @param timeoutSeconds 超时时间（秒）
     * @return CompletableFuture包装的结果
     */
    public static CompletableFuture<String> handleStreamResponseAsync(InputStream inputStream, int timeoutSeconds) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return handleStreamResponse(inputStream, timeoutSeconds);
            } catch (Exception e) {
                throw new RuntimeException("处理流式响应失败", e);
            }
        }).orTimeout(timeoutSeconds, TimeUnit.SECONDS);
    }

    /**
     * 处理流式响应，支持回调函数
     * @param inputStream 响应流
     * @param consumer 流式数据消费者，用于处理增量数据
     * @param complete 完成回调，用于处理最终结果
     * @throws IOException IO异常
     */
    public static void handleStreamResponse(InputStream inputStream, 
                                          Consumer<String> consumer,
                                          Consumer<String> complete) 
            throws IOException {
        
        String result = "";
        String currentEvent = null;
        String currentData = null;
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int lineCount = 0;
            
            while ((line = reader.readLine()) != null) {
                lineCount++;
                log.debug("第{}行: {}", lineCount, line);
                
                if (line.startsWith(EVENT_PREFIX)) {
                    currentEvent = line.substring(EVENT_PREFIX.length()).trim();
                    log.debug("收到事件: {}", currentEvent);
                } else if (line.startsWith(DATA_PREFIX)) {
                    currentData = line.substring(DATA_PREFIX.length()).trim();
                    log.debug("收到数据: {}", currentData);
                    
                    // 处理数据
                    if (currentEvent != null && currentData != null) {
                        String content = processEventWithCallback(currentEvent, currentData, consumer);
                        if (content != null) {
                            result = content;
                            log.info("提取到第一个answer消息: {}", content);
                        }
                    }
                } else if (line.trim().isEmpty()) {
                    // 空行，重置当前事件和数据
                    currentEvent = null;
                    currentData = null;
                } else {
                    log.debug("未识别的行: {}", line);
                }
            }
            
            log.debug("流式响应处理完成，总共处理{}行，最终结果长度: {}", lineCount, result.length());
        }
        
        String finalResult = result.trim();
        log.info("CozeStreamHandler最终返回结果: '{}', 长度: {}", finalResult, finalResult.length());
        
        // 调用完成回调
        if (complete != null) {
            complete.accept(finalResult);
        }
    }

    /**
     * 处理消息完成事件（带回调版本）
     * @param data 事件数据
     * @param consumer 流式数据消费者
     * @return 消息内容
     */
    private static String processMessageCompletedWithCallback(String data, Consumer<String> consumer) {
        try {
            JsonNode messageNode = OBJECT_MAPPER.readTree(data);
            String messageId = messageNode.get("id").asText();
            String type = messageNode.get("type").asText();
            String content = messageNode.get("content").asText();
            String contentType = messageNode.get("content_type").asText();
            
            log.debug("消息完成: id={}, type={}, content_type={}", messageId, type, contentType);
            
            // 只处理第一个answer类型的文本消息
            if ("answer".equals(type)) {
                log.info("找到第一个answer消息: {}", content);
                // 调用消费者回调
                if (consumer != null) {
                    consumer.accept(content);
                }
                return content;
            }
            
            log.debug("跳过消息: type={}, content_type={}", type, contentType);
            return null;
        } catch (Exception e) {
            log.error("处理消息完成事件失败: {}", data, e);
            return null;
        }
    }

    /**
     * 处理消息增量事件（带回调版本）
     * @param data 事件数据
     * @param consumer 流式数据消费者
     * @return 增量内容
     */
    private static String processMessageDeltaWithCallback(String data, Consumer<String> consumer) {
        try {
            JsonNode messageNode = OBJECT_MAPPER.readTree(data);
            String messageId = messageNode.get("id").asText();
            String type = messageNode.get("type").asText();
            String content = messageNode.get("content").asText();
            String contentType = messageNode.get("content_type").asText();
            
            log.debug("消息增量: id={}, type={}, content_type={}, content={}", 
                     messageId, type, contentType, content);
            
            // 只处理answer类型的文本消息
            if ("answer".equals(type) && "text".equals(contentType)) {
                log.debug("返回增量内容: {}", content);
                // 调用消费者回调
                if (consumer != null) {
                    consumer.accept(content);
                }
                return content;
            }
            
            log.debug("跳过非answer/text增量消息: type={}, content_type={}", type, contentType);
            return null;
        } catch (Exception e) {
            log.error("处理消息增量事件失败: {}", data, e);
            return null;
        }
    }

    /**
     * 处理具体的事件（带回调版本）
     * @param event 事件类型
     * @param data 事件数据
     * @param consumer 流式数据消费者
     * @return 处理后的内容，如果不需要添加到结果中则返回null
     */
    private static String processEventWithCallback(String event, String data, Consumer<String> consumer) {
        try {
            log.debug("处理事件: {} -> {}", event, data);
            
            switch (event) {
                case CHAT_COMPLETED_EVENT:
                    log.debug("聊天完成: {}", data);
                    return null;
                    
                case CHAT_FAILED_EVENT:
                    log.error("聊天失败: {}", data);
                    JsonNode errorNode = OBJECT_MAPPER.readTree(data);
                    String errorMsg = errorNode.has("msg") ? errorNode.get("msg").asText() : "未知错误";
                    throw new RuntimeException("Coze API调用失败: " + errorMsg);
                    
                case MESSAGE_COMPLETED_EVENT:
                    return processMessageCompletedWithCallback(data, consumer);
                    
                case MESSAGE_DELTA_EVENT:
                    return processMessageDeltaWithCallback(data, consumer);
                    
                case DONE_EVENT:
                    log.debug("流式响应结束");
                    return null;
                    
                default:
                    log.debug("未处理的事件类型: {} -> {}", event, data);
                    return null;
            }
        } catch (Exception e) {
            log.error("处理事件失败: event={}, data={}", event, data, e);
            return null;
        }
    }

    /**
     * 处理具体的事件
     * @param event 事件类型
     * @param data 事件数据
     * @return 处理后的内容，如果不需要添加到结果中则返回null
     */
    private static String processEvent(String event, String data) {
        try {
            log.debug("处理事件: {} -> {}", event, data);
            
            switch (event) {
                case CHAT_COMPLETED_EVENT:
                    log.debug("聊天完成: {}", data);
                    return null;
                    
                case CHAT_FAILED_EVENT:
                    log.error("聊天失败: {}", data);
                    JsonNode errorNode = OBJECT_MAPPER.readTree(data);
                    String errorMsg = errorNode.has("msg") ? errorNode.get("msg").asText() : "未知错误";
                    throw new RuntimeException("Coze API调用失败: " + errorMsg);
                    
                case MESSAGE_COMPLETED_EVENT:
                    return processMessageCompleted(data);
                    
                case MESSAGE_DELTA_EVENT:
                    return null;
                    
                case DONE_EVENT:
                    log.debug("流式响应结束");
                    return null;
                    
                default:
                    log.debug("未处理的事件类型: {} -> {}", event, data);
                    return null;
            }
        } catch (Exception e) {
            log.error("处理事件失败: event={}, data={}", event, data, e);
            return null;
        }
    }

    /**
     * 处理消息完成事件
     * @param data 事件数据
     * @param foundAnswer 是否已找到answer消息
     * @return 消息内容
     */
    private static String processMessageCompleted(String data) {
        try {
            JsonNode messageNode = OBJECT_MAPPER.readTree(data);
            String messageId = messageNode.get("id").asText();
            String type = messageNode.get("type").asText();
            String content = messageNode.get("content").asText();
            String contentType = messageNode.get("content_type").asText();
            
            log.debug("消息完成: id={}, type={}, content_type={}", messageId, type, contentType);
            
            // 只处理第一个answer类型的文本消息
            if ("answer".equals(type)) {
                log.info("找到第一个answer消息: {}", content);
                return content;
            }
            
            log.debug("跳过消息: type={}, content_type={}", type, contentType);
            return null;
        } catch (Exception e) {
            log.error("处理消息完成事件失败: {}", data, e);
            return null;
        }
    }

    /**
     * 处理消息增量事件
     * @param data 事件数据
     * @return 增量内容
     */
    private static String processMessageDelta(String data) {
        try {
            JsonNode messageNode = OBJECT_MAPPER.readTree(data);
            String messageId = messageNode.get("id").asText();
            String type = messageNode.get("type").asText();
            String content = messageNode.get("content").asText();
            String contentType = messageNode.get("content_type").asText();
            
            log.debug("消息增量: id={}, type={}, content_type={}, content={}", 
                     messageId, type, contentType, content);
            
            // 只处理answer类型的文本消息
            if ("answer".equals(type) && "text".equals(contentType)) {
                log.debug("返回增量内容: {}", content);
                return content;
            }
            
            log.debug("跳过非answer/text增量消息: type={}, content_type={}", type, contentType);
            return null;
        } catch (Exception e) {
            log.error("处理消息增量事件失败: {}", data, e);
            return null;
        }
    }

    /**
     * 解析流式响应中的JSON数据
     * @param data 原始数据字符串
     * @return 解析后的JsonNode
     */
    public static JsonNode parseStreamData(String data) {
        try {
            return OBJECT_MAPPER.readTree(data);
        } catch (Exception e) {
            log.error("解析流式数据失败: {}", data, e);
            return null;
        }
    }

    /**
     * 检查是否为流式响应结束标记
     * @param line 响应行
     * @return 是否为结束标记
     */
    public static boolean isStreamEnd(String line) {
        return DONE_EVENT.equals(line.trim());
    }

    /**
     * 检查是否为聊天完成事件
     * @param event 事件类型
     * @return 是否为聊天完成
     */
    public static boolean isChatCompleted(String event) {
        return CHAT_COMPLETED_EVENT.equals(event);
    }

    /**
     * 检查是否为聊天失败事件
     * @param event 事件类型
     * @return 是否为聊天失败
     */
    public static boolean isChatFailed(String event) {
        return CHAT_FAILED_EVENT.equals(event);
    }
}

