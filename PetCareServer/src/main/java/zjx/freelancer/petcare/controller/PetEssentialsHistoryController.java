package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.PetHistoryRequest;
import zjx.freelancer.petcare.entity.PetEssentialsHistory;
import zjx.freelancer.petcare.service.PetEssentialsHistoryService;

import java.util.List;

/**
 * 宠物重要事件记录控制器
 * 处理宠物重要事件记录相关的HTTP请求
 */
@Path("/api/pet-essentials-history")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PetEssentialsHistoryController {
    
    @Inject
    PetEssentialsHistoryService petHistoryService;
    
    /**
     * 创建宠物重要事件记录
     * @param request 记录请求
     * @return 创建的记录
     */
    @POST
    @RolesAllowed("user")
    public ApiResponse<PetEssentialsHistory> createHistory(@Valid PetHistoryRequest request) {
        PetEssentialsHistory history = petHistoryService.createHistory(request);
        return ApiResponse.success(history, "创建记录成功");
    }
    
    /**
     * 获取宠物的所有重要事件记录
     * @param petId 宠物ID
     * @return 记录列表
     */
    @GET
    @Path("/pet/{petId}")
    @RolesAllowed("user")
    public ApiResponse<List<PetEssentialsHistory>> getHistoriesByPetId(@PathParam("petId") Long petId) {
        List<PetEssentialsHistory> histories = petHistoryService.getHistoriesByPetId(petId);
        return ApiResponse.success(histories, "获取记录成功");
    }
    
    /**
     * 根据宠物ID和事件类型获取记录
     * @param petId 宠物ID
     * @param eventType 事件类型
     * @return 记录列表
     */
    @GET
    @Path("/pet/{petId}/type/{eventType}")
    @RolesAllowed("user")
    public ApiResponse<List<PetEssentialsHistory>> getHistoriesByPetIdAndEventType(
            @PathParam("petId") Long petId,
            @PathParam("eventType") String eventType) {
        List<PetEssentialsHistory> histories = petHistoryService.getHistoriesByPetIdAndEventType(petId, eventType);
        return ApiResponse.success(histories, "获取记录成功");
    }
    
    /**
     * 获取宠物某类型事件的最近一条记录
     * @param petId 宠物ID
     * @param eventType 事件类型
     * @return 最近的记录
     */
    @GET
    @Path("/pet/{petId}/type/{eventType}/latest")
    @RolesAllowed("user")
    public ApiResponse<PetEssentialsHistory> getLatestHistory(
            @PathParam("petId") Long petId,
            @PathParam("eventType") String eventType) {
        PetEssentialsHistory history = petHistoryService.getLatestHistory(petId, eventType);
        return ApiResponse.success(history, "获取最近记录成功");
    }
    
    /**
     * 更新记录
     * @param id 记录ID
     * @param request 更新请求
     * @return 更新后的记录
     */
    @PUT
    @Path("/{id}")
    @RolesAllowed("user")
    public ApiResponse<PetEssentialsHistory> updateHistory(
            @PathParam("id") Long id,
            @Valid PetHistoryRequest request) {
        PetEssentialsHistory history = petHistoryService.updateHistory(id, request);
        return ApiResponse.success(history, "更新记录成功");
    }
    
    /**
     * 删除历史记录
     * @param id 历史记录ID
     * @return 删除结果
     */
    @DELETE
    @Path("/{id}")
    @RolesAllowed("user")
    public ApiResponse<String> deleteHistory(@PathParam("id") Long id) {
        petHistoryService.deleteHistory(id);
        return ApiResponse.success("删除历史记录成功");
    }
}
