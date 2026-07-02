package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.websocket.DiagnosisWebSocketHandler;

/**
 * WebSocket监控控制器
 * 提供WebSocket会话的监控和管理功能
 */
@Path("/api/websocket")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WebSocketMonitorController {
    
    @Inject
    DiagnosisWebSocketHandler diagnosisWebSocketHandler;
    
    /**
     * 获取WebSocket会话统计信息
     * @return 会话统计信息
     */
    @GET
    @Path("/stats")
    @RolesAllowed("admin")
    public ApiResponse<String> getSessionStats() {
        String stats = diagnosisWebSocketHandler.getSessionStats();
        return ApiResponse.success(stats, "获取会话统计信息成功");
    }
    
    /**
     * 获取活跃会话数量
     * @return 活跃会话数量
     */
    @GET
    @Path("/count")
    @RolesAllowed("admin")
    public ApiResponse<Integer> getActiveSessionCount() {
        int count = diagnosisWebSocketHandler.getActiveSessionCount();
        return ApiResponse.success(count, "获取活跃会话数量成功");
    }
    
    /**
     * 检查指定会话是否活跃
     * @param sessionId 会话ID
     * @return 会话状态
     */
    @GET
    @Path("/session/{sessionId}/status")
    @RolesAllowed("admin")
    public ApiResponse<Boolean> getSessionStatus(@PathParam("sessionId") String sessionId) {
        boolean isActive = diagnosisWebSocketHandler.isSessionActive(sessionId);
        return ApiResponse.success(isActive, "获取会话状态成功");
    }
    
    /**
     * 强制清理所有WebSocket会话
     * @return 清理结果
     */
    @POST
    @Path("/cleanup")
    @RolesAllowed("admin")
    public ApiResponse<String> forceCleanupAllSessions() {
        diagnosisWebSocketHandler.forceCleanupAllSessions();
        return ApiResponse.success("所有会话已强制清理");
    }
}
