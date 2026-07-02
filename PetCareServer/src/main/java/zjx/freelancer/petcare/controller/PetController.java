package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.PetRegistrationRequest;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.PetDetail;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.filter.UserContext;
import zjx.freelancer.petcare.service.PetService;

/**
 * 宠物控制器
 * 处理宠物相关的HTTP请求
 */
@Path("/api/pets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PetController {
    
    @Inject
    PetService petService;
    
    /**
     * 获取用户的宠物（第一阶段：一个用户只有一只宠物）
     * @return 用户的宠物
     */
    @GET
    @RolesAllowed("user")
    public ApiResponse<Pet> getUserPet() {
        String userIdentity = UserContext.getCurrentUserIdentity();
        Pet pet = petService.getPetByUserId(userIdentity);
        return ApiResponse.success(pet, "获取宠物成功");
    }

    /**
     * 获取用户的宠物详情（第一阶段：一个用户只有一只宠物）
     * @return 用户宠物的详情
     */
    @GET
    @Path("/details")
    @RolesAllowed("user")
    public ApiResponse<PetDetail> getUserPetDetails() {
        String userIdentity = UserContext.getCurrentUserIdentity();
        PetDetail petDetail = petService.getPetDetailByUserId(userIdentity);
        return ApiResponse.success(petDetail, "获取宠物详情成功");
    }
    
    /**
     * 更新宠物信息
     * @param petId 宠物ID
     * @param petRequest 更新请求
     * @return 更新后的宠物信息
     */
    @PUT
    @Path("/{id}")
    @RolesAllowed("user")
    public ApiResponse<Pet> updatePet(@PathParam("id") Long petId,
                                    @Valid PetRegistrationRequest petRequest) {
        Pet pet = petService.getPetById(petId);
        Pet updatedPet = petService.updatePet(pet, petRequest);
        return ApiResponse.success(updatedPet, "更新宠物信息成功");
    }
    
    /**
     * 删除宠物
     * @param petId 宠物ID
     * @return 删除结果
     */
    @DELETE
    @Path("/{id}")
    @RolesAllowed("user")
    public ApiResponse<String> deletePet(@PathParam("id") Long petId) {
        Pet pet = petService.getPetById(petId);
        petService.deletePet(pet);
        return ApiResponse.success("宠物删除成功");
    }
}
