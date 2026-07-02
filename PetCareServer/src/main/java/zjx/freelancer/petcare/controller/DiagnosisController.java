package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.*;
import zjx.freelancer.petcare.service.DiagnosisService;
import zjx.freelancer.petcare.utils.Convertor;

import java.util.List;

/**
 * 诊断控制器
 * 处理诊断会话相关的HTTP请求
 */
@Path("/api/diagnosis")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DiagnosisController {
    
    @Inject
    DiagnosisService diagnosisService;
    
    /**
     * 创建诊断会话
     * @return 创建的会话响应
     */
    @PUT
    @Path("/sessions")
    @RolesAllowed("user")
    public ApiResponse<DiagnosisSessionResponse> createSession() {
        DiagnosisSessionResponse response = Convertor.convertToSessionResponse(diagnosisService.createSession());
        return ApiResponse.success(response, "创建诊断会话成功");
    }

       /**
     * 根据会话ID获取会话详情
     * @param petId 宠物ID
     * @return 会话详情
     */
    @GET
    @Path("/sessions/{petId}")
    @RolesAllowed("user")
    public ApiResponse<List<DiagnosisSessionResponse>> getPetSessions(@PathParam("petId") Long petId) {
        List<DiagnosisSessionResponse> sessions = diagnosisService.getPetSessions(petId)
                .stream().map(Convertor::convertToSessionResponse).toList();
        return ApiResponse.success(sessions, "获取宠物会话列表成功");
    }

    /**
     * 根据会话ID获取会话详情
     * @param sessionId 会话ID
     * @return 会话详情
     */
    @GET
    @Path("/sessions/{sessionId}")
    @RolesAllowed("user")
    public ApiResponse<DiagnosisSessionResponse> getSessionById(@PathParam("sessionId") String sessionId) {
        DiagnosisSessionResponse response = Convertor.convertToSessionResponse(diagnosisService.getSessionById(sessionId));
        return ApiResponse.success(response, "获取会话详情成功");
    }
    
    /**
     * 获取会话的聊天记录
     * @param sessionId 会话ID
     * @return 聊天记录列表
     */
    @GET
    @Path("/sessions/{sessionId}/chats")
    @RolesAllowed("user")
    public ApiResponse<List<ChatMessageResponse>> getSessionChats(@PathParam("sessionId") String sessionId) {
        List<ChatMessageResponse> chats = diagnosisService.getSessionChats(sessionId)
                .stream().map(Convertor::convertToChatResponse).toList();
        return ApiResponse.success(chats, "获取聊天记录成功");
    }
    
    /**
     * 完成诊断会话
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @PUT
    @Path("/sessions/{sessionId}/complete")
    @RolesAllowed("user")
    public ApiResponse<String> completeSession(@PathParam("sessionId") String sessionId) {
        diagnosisService.completeSession(sessionId);
        return ApiResponse.success("会话已完成");
    }
    
    /**
     * 取消诊断会话
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @PUT
    @Path("/sessions/{sessionId}/cancel")
    @RolesAllowed("user")
    public ApiResponse<String> cancelSession(@PathParam("sessionId") String sessionId) {
        diagnosisService.cancelSession(sessionId);
        return ApiResponse.success("会话已取消");
    }
    
    /**
     * 删除诊断会话
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @DELETE
    @Path("/sessions/{sessionId}")
    @RolesAllowed("user")
    public ApiResponse<String> deleteSession(@PathParam("sessionId") String sessionId) {
        diagnosisService.deleteSession(sessionId);
        return ApiResponse.success("会话已删除");
    }
}
