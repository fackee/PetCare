# WebSocket内存优化方案

## 问题分析

原始的WebSocket实现使用简单的`ConcurrentHashMap`存储所有会话连接，存在以下问题：

1. **内存泄漏风险**: 用户断开连接后，会话可能不会被及时清理
2. **OOM风险**: 大量用户同时连接时，内存占用会无限增长
3. **资源浪费**: 长时间不活跃的会话占用系统资源
4. **缺乏监控**: 无法监控会话状态和资源使用情况

## 优化方案

### 1. 会话生命周期管理

#### 会话超时机制
```java
// 会话超时时间（30分钟）
private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000;

// 清理间隔（5分钟）
private static final long CLEANUP_INTERVAL_MS = 5 * 60 * 1000;
```

#### 活动时间跟踪
```java
// 会话最后活动时间记录
private final Map<String, Long> sessionLastActivity = new ConcurrentHashMap<>();

// 更新会话活动时间
private void updateSessionActivity(String sessionId) {
    sessionLastActivity.put(sessionId, System.currentTimeMillis());
}
```

### 2. 定期清理机制

#### 自动清理任务
```java
// 定期清理任务
private final ScheduledExecutorService cleanupExecutor = Executors.newSingleThreadScheduledExecutor();

// 启动定期清理任务
cleanupExecutor.scheduleAtFixedRate(this::cleanupInactiveSessions, 
        CLEANUP_INTERVAL_MS, CLEANUP_INTERVAL_MS, TimeUnit.MILLISECONDS);
```

#### 清理逻辑
```java
private void cleanupInactiveSessions() {
    long currentTime = System.currentTimeMillis();
    
    // 清理超时的会话
    sessionLastActivity.entrySet().removeIf(entry -> {
        String sessionId = entry.getKey();
        long lastActivity = entry.getValue();
        
        if (currentTime - lastActivity > SESSION_TIMEOUT_MS) {
            WebSocketConnection connection = sessions.remove(sessionId);
            if (connection != null && connection.isOpen()) {
                connection.close();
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
            return true;
        }
        return false;
    });
}
```

### 3. 会话数限制

#### 最大会话数限制
```java
// 最大会话数限制
private static final int MAX_SESSIONS = 1000;

// 检查会话数限制
private boolean canCreateNewSession() {
    return sessions.size() < MAX_SESSIONS;
}
```

#### 连接拒绝机制
```java
@OnOpen
public void onOpen(WebSocketConnection connection, @PathParam String sessionId) {
    // 检查会话数限制
    if (!canCreateNewSession()) {
        Log.warn("达到最大会话数限制，拒绝新连接: " + sessionId);
        connection.close();
        return;
    }
    
    // 添加新会话
    sessions.put(sessionId, connection);
    updateSessionActivity(sessionId);
}
```

### 4. 资源清理机制

#### 连接关闭清理
```java
@OnClose
public void onClose(WebSocketConnection connection, @PathParam String sessionId) {
    cleanupSession(sessionId);
}

@OnError
public void onError(WebSocketConnection connection, @PathParam String sessionId, Throwable throwable) {
    cleanupSession(sessionId);
}

private void cleanupSession(String sessionId) {
    sessions.remove(sessionId);
    sessionLastActivity.remove(sessionId);
}
```

#### 发送失败清理
```java
public void sendAiResponse(String sessionId, String content, boolean isComplete) {
    WebSocketConnection connection = sessions.get(sessionId);
    if (connection != null && connection.isOpen()) {
        try {
            connection.sendText(content);
        } catch (Exception e) {
            // 发送失败，清理会话
            cleanupSession(sessionId);
        }
    } else {
        // 连接不存在或已关闭，清理会话
        cleanupSession(sessionId);
    }
}
```

### 5. 生命周期管理

#### 应用启动初始化
```java
@ApplicationScoped
public class WebSocketConfig {
    @Inject
    DiagnosisWebSocketHandler diagnosisWebSocketHandler;
    
    void onStart(@Observes StartupEvent event) {
        diagnosisWebSocketHandler.init();
    }
}
```

#### 应用关闭清理
```java
public void destroy() {
    // 关闭清理任务
    cleanupExecutor.shutdown();
    
    // 清理所有会话
    forceCleanupAllSessions();
}
```

### 6. 监控和管理

#### 会话统计
```java
public String getSessionStats() {
    return String.format("活跃会话数: %d, 最大限制: %d, 超时时间: %d分钟", 
            sessions.size(), MAX_SESSIONS, SESSION_TIMEOUT_MS / (60 * 1000));
}
```

#### 管理接口
```java
@Path("/api/websocket")
public class WebSocketMonitorController {
    
    @GET
    @Path("/stats")
    @RolesAllowed("admin")
    public Response getSessionStats() {
        String stats = diagnosisWebSocketHandler.getSessionStats();
        return Response.ok("{\"stats\":\"" + stats + "\"}").build();
    }
    
    @POST
    @Path("/cleanup")
    @RolesAllowed("admin")
    public Response forceCleanupAllSessions() {
        diagnosisWebSocketHandler.forceCleanupAllSessions();
        return Response.ok("{\"message\":\"所有会话已强制清理\"}").build();
    }
}
```

## 优化效果

### 1. 内存使用优化
- **自动清理**: 定期清理非活跃会话，防止内存泄漏
- **会话限制**: 限制最大会话数，防止内存无限增长
- **及时清理**: 连接断开时立即清理资源

### 2. 性能优化
- **活动跟踪**: 只跟踪活跃会话，减少无效操作
- **批量清理**: 定期批量清理，避免频繁的单个清理操作
- **连接复用**: 避免重复连接，提高资源利用率

### 3. 稳定性提升
- **异常处理**: 完善的异常处理和资源清理
- **监控能力**: 提供会话状态监控和管理功能
- **优雅关闭**: 应用关闭时正确清理所有资源

### 4. 可维护性
- **配置化**: 超时时间、清理间隔等参数可配置
- **日志记录**: 详细的操作日志，便于问题排查
- **管理接口**: 提供管理接口，便于运维管理

## 配置参数

### 1. 超时配置
```properties
# WebSocket会话超时时间（毫秒）
websocket.session.timeout=1800000

# 清理任务执行间隔（毫秒）
websocket.cleanup.interval=300000
```

### 2. 限制配置
```properties
# 最大WebSocket会话数
websocket.max.sessions=1000
```

### 3. 监控配置
```properties
# 是否启用WebSocket监控
websocket.monitor.enabled=true

# 监控日志级别
websocket.monitor.log.level=INFO
```

## 使用建议

### 1. 生产环境配置
- 根据服务器内存情况调整`MAX_SESSIONS`
- 根据业务需求调整`SESSION_TIMEOUT_MS`
- 启用监控和日志记录

### 2. 监控指标
- 活跃会话数量
- 会话创建/销毁频率
- 内存使用情况
- 清理任务执行情况

### 3. 告警设置
- 会话数接近上限时告警
- 清理任务执行失败时告警
- 内存使用异常时告警

## 总结

通过实施这套WebSocket内存优化方案，我们解决了原始实现中的内存泄漏和OOM风险问题：

1. **自动清理机制**: 定期清理非活跃会话，防止内存泄漏
2. **会话数限制**: 限制最大会话数，防止内存无限增长
3. **生命周期管理**: 完善的资源创建和销毁机制
4. **监控和管理**: 提供会话状态监控和管理功能
5. **异常处理**: 完善的异常处理和资源清理机制

这套方案确保了WebSocket服务在高并发场景下的稳定性和可扩展性，同时提供了良好的监控和管理能力。
