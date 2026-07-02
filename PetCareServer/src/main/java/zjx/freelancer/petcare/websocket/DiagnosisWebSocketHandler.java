package zjx.freelancer.petcare.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.websockets.next.*;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import zjx.freelancer.petcare.dto.ChatMessageRequest;
import zjx.freelancer.petcare.dto.ChatMessageResponse;
import zjx.freelancer.petcare.entity.DiagnosisChat;
import zjx.freelancer.petcare.service.DiagnosisService;
import zjx.freelancer.petcare.utils.JsonUtils;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 诊断WebSocket处理器
 * 处理诊断会话的实时通信
 */
@WebSocket(path = "/ws/diagnosis/{sessionId}")
@ApplicationScoped
@Slf4j
public class DiagnosisWebSocketHandler {

    @Inject
    DiagnosisService diagnosisService;

    // 存储WebSocket会话 - 使用弱引用和定期清理
    private final Map<String, WebSocketConnection> sessions = new ConcurrentHashMap<>();

    // 会话最后活动时间记录
    private final Map<String, Long> sessionLastActivity = new ConcurrentHashMap<>();

    // 定期清理任务
    private final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor();

    // 会话超时时间（10分钟）
    private static final long SESSION_TIMEOUT_MS = 10 * 60 * 1000;

    // 清理间隔（5分钟）
    private static final long CLEANUP_INTERVAL_MS = 5 * 60 * 1000;

    // 最大会话数限制
    private static final int MAX_SESSIONS = 1000;

    /**
     * 初始化清理任务
     */
    public void init() {
        // 启动定期清理任务
        cleanupExecutor.scheduleAtFixedRate(this::cleanupInactiveSessions,
                CLEANUP_INTERVAL_MS, CLEANUP_INTERVAL_MS, TimeUnit.MILLISECONDS);
        log.info("WebSocket会话清理任务已启动");
    }

    /**
     * 清理非活跃会话
     */
    private void cleanupInactiveSessions() {
        try {
            long currentTime = System.currentTimeMillis();

            // 清理超时的会话
            sessionLastActivity.entrySet().removeIf(entry -> {
                String sessionId = entry.getKey();
                long lastActivity = entry.getValue();

                if (currentTime - lastActivity > SESSION_TIMEOUT_MS) {
                    WebSocketConnection connection = sessions.remove(sessionId);
                    if (connection != null && connection.isOpen()) {
                        try {
                            connection.close();
                            log.info("清理超时会话: {}", sessionId);
                        } catch (Exception e) {
                            log.warn("关闭超时会话失败: {}", sessionId, e);
                        }
                    }
                    return true;
                }
                return false;
            });

            // 清理已关闭的连接
            sessions.entrySet().removeIf(entry -> {
                String sessionId = entry.getKey();
                WebSocketConnection connection = entry.getValue();

                if (!connection.isOpen()) {
                    sessionLastActivity.remove(sessionId);
                    log.info("清理已关闭的会话: {}", sessionId);
                    return true;
                }
                return false;
            });

        } catch (Exception e) {
            log.error("清理非活跃会话时发生错误", e);
        }
    }

    /**
     * 检查会话数限制
     *
     * @return 是否可以创建新会话
     */
    private boolean canCreateNewSession() {
        return sessions.size() < MAX_SESSIONS;
    }

    /**
     * 更新会话活动时间
     *
     * @param sessionId 会话ID
     */
    private void updateSessionActivity(String sessionId) {
        sessionLastActivity.put(sessionId, System.currentTimeMillis());
    }

    /**
     * WebSocket连接建立
     *
     * @param connection WebSocket连接
     * @param sessionId  诊断会话ID
     */
    @OnOpen
    public void onOpen(WebSocketConnection connection, @PathParam String sessionId) {
        log.info("WebSocket连接建立，会话ID: {}, 当前会话数: {} ", sessionId, sessions.size());

        // 检查会话数限制
        if (!canCreateNewSession()) {
            log.warn("达到最大会话数限制，拒绝新连接: {}", sessionId);
            try {
                connection.close();
            } catch (Exception e) {
                log.error("关闭连接失败", e);
            }
            return;
        }

        // 清理已存在的会话（如果有）
        WebSocketConnection existingConnection = sessions.get(sessionId);
        if (existingConnection != null && existingConnection.isOpen()) {
            try {
                existingConnection.close();
                log.info("关闭已存在的会话: {} ", sessionId);
            } catch (Exception e) {
                log.warn("关闭已存在会话失败: {} ", sessionId, e);
            }
        }

        // 添加新会话
        sessions.put(sessionId, connection);
        updateSessionActivity(sessionId);
    }

    /**
     * 接收客户端消息
     *
     * @param message    客户端消息
     * @param connection WebSocket连接
     * @param sessionId  诊断会话ID
     */
    @OnTextMessage
    public Multi<String> onMessage(String message, WebSocketConnection connection, @PathParam String sessionId) {
        try {
            log.info("收到WebSocket消息，会话ID: {} , 消息: {}", sessionId, message);

            // 更新会话活动时间
            updateSessionActivity(sessionId);

            // 解析消息
            ChatMessageRequest request = JsonUtils.fromJson(message, ChatMessageRequest.class);
            if(Objects.isNull(request)){
                return Multi.createFrom().failure(new RuntimeException("request is null: " + message));
            }
            request.setSessionId(sessionId);
            final String uid = UUID.randomUUID().toString();
            final ChatMessageResponse completeResponse = new ChatMessageResponse();
            completeResponse.setId(uid);
            completeResponse.setContent("");
            completeResponse.setRole(DiagnosisChat.ChatRole.AI.name());
            completeResponse.setMessageType(DiagnosisChat.MessageType.TEXT.name());
            completeResponse.setSessionId(sessionId);
            completeResponse.setMetadata("{\"complete\": true}");
            final String completeMarker = JsonUtils.toJson(completeResponse);
            // 处理用户消息，获取流式响应
            return diagnosisService.processUserMessage(request)
                    .map(chunk -> {
                        // 每个chunk转换为JSON格式的ChatMessageResponse
                        ChatMessageResponse response = new ChatMessageResponse();
                        response.setId(uid);
                        response.setContent(chunk);
                        response.setRole(DiagnosisChat.ChatRole.AI.name());
                        response.setMessageType(DiagnosisChat.MessageType.TEXT.name());
                        response.setSessionId(sessionId);
                        return JsonUtils.toJson(response);
                    })
                    .filter(Objects::nonNull)
                    .concatMap((i) -> Multi.createFrom().items(i, completeMarker));
        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            return Multi.createFrom().failure(e);
        }
    }

    /**
     * WebSocket连接错误
     *
     * @param connection WebSocket连接
     * @param sessionId  诊断会话ID
     * @param throwable  异常
     */
    @OnError
    public void onError(WebSocketConnection connection, @PathParam String sessionId, Throwable throwable) {
        log.error("WebSocket连接错误，会话ID: {}, 错误: ", sessionId, throwable);
        cleanupSession(sessionId);
    }

    /**
     * 清理会话资源
     *
     * @param sessionId 会话ID
     */
    private void cleanupSession(String sessionId) {
        sessions.remove(sessionId);
        sessionLastActivity.remove(sessionId);
        log.info("已清理会话资源: {} , 当前活跃会话数: {}", sessionId, sessions.size());
    }

    /**
     * 从WebSocket连接中获取用户ID
     * 这里需要根据实际的认证方式实现
     *
     * @param connection WebSocket连接
     * @return 用户ID
     */
    private Long getUserIdFromConnection(WebSocketConnection connection) {
        // 这里需要根据实际的认证方式实现
        // 可能需要从JWT token中解析用户ID
        // 或者从WebSocket连接参数中获取
        return 1L; // 临时返回，实际实现需要根据认证方式调整
    }

    /**
     * 从WebSocket连接中获取苹果用户ID
     * 这里需要根据实际的认证方式实现
     *
     * @param connection WebSocket连接
     * @return 苹果用户ID
     */
    private String getAppleUserIdFromConnection(WebSocketConnection connection) {
        // 这里需要根据实际的认证方式实现
        // 可能需要从JWT token中解析苹果用户ID
        // 或者从WebSocket连接参数中获取
        return "apple_user_123"; // 临时返回，实际实现需要根据认证方式调整
    }

    /**
     * 获取活跃的WebSocket会话数量
     *
     * @return 活跃会话数量
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }

    /**
     * 检查会话是否活跃
     *
     * @param sessionId 会话ID
     * @return 是否活跃
     */
    public boolean isSessionActive(String sessionId) {
        WebSocketConnection connection = sessions.get(sessionId);
        return connection != null && connection.isOpen();
    }

    /**
     * 获取会话统计信息
     *
     * @return 会话统计信息
     */
    public String getSessionStats() {
        return String.format("活跃会话数: %d, 最大限制: %d, 超时时间: %d分钟",
                sessions.size(), MAX_SESSIONS, SESSION_TIMEOUT_MS / (60 * 1000));
    }

    /**
     * 强制清理所有会话
     */
    public void forceCleanupAllSessions() {
        log.info("开始强制清理所有会话");
        int count = 0;

        for (String sessionId : sessions.keySet()) {
            WebSocketConnection connection = sessions.get(sessionId);
            if (connection != null && connection.isOpen()) {
                try {
                    connection.close();
                    count++;
                } catch (Exception e) {
                    log.warn("强制关闭会话失败: {}", sessionId, e);
                }
            }
        }

        sessions.clear();
        sessionLastActivity.clear();

        log.info("强制清理完成，共清理 {} 个会话", count);
    }

    /**
     * 销毁资源
     */
    public void destroy() {
        log.info("开始销毁WebSocket处理器资源");

        // 关闭清理任务
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // 清理所有会话
        forceCleanupAllSessions();

        log.info("WebSocket处理器资源销毁完成");
    }
}
