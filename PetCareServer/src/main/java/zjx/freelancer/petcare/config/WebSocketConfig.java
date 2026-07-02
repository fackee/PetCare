package zjx.freelancer.petcare.config;

import io.quarkus.runtime.StartupEvent;
import io.quarkus.runtime.ShutdownEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import zjx.freelancer.petcare.websocket.DiagnosisWebSocketHandler;

/**
 * WebSocket配置类
 * 管理WebSocket处理器的生命周期
 */
@ApplicationScoped
public class WebSocketConfig {
    
    @Inject
    DiagnosisWebSocketHandler diagnosisWebSocketHandler;
    
    /**
     * 应用启动时初始化WebSocket处理器
     * @param event 启动事件
     */
    void onStart(@Observes StartupEvent event) {
        diagnosisWebSocketHandler.init();
    }
    
    /**
     * 应用关闭时清理WebSocket资源
     * @param event 关闭事件
     */
    void onStop(@Observes ShutdownEvent event) {
        diagnosisWebSocketHandler.destroy();
    }
}
