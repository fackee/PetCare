package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.CharacteristicRequest;
import zjx.freelancer.petcare.dto.CharacteristicResponse;
import zjx.freelancer.petcare.dto.CharacteristicHistoryRequest;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;
import zjx.freelancer.petcare.service.CharacteristicService;
import zjx.freelancer.petcare.service.PetService;
import zjx.freelancer.petcare.utils.Convertor;

import java.util.List;
import java.util.Objects;

/**
 * 宠物特征信息控制器
 * 处理宠物特征信息相关的HTTP请求
 */
@Path("/api/characteristics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CharacteristicController {
    
    @Inject
    CharacteristicService characteristicService;

    @Inject
    PetService petService;

    /**
     * 创建新的特征信息记录
     * @param request 特征信息请求
     * @return 创建的特征信息响应
     */
    @POST
    @RolesAllowed("user")
    public ApiResponse<CharacteristicResponse> createCharacteristic(@Valid CharacteristicRequest request) {
        PetCharacteristic characteristic = characteristicService.createCharacteristic(request);
        return ApiResponse.success(Convertor.convertToCharacteristicResponse(characteristic), "创建特征信息成功");
    }
    
    /**
     * 获取当前宠物的所有特征信息记录
     * @return 特征信息列表
     */
    @GET
    @Path("/pet/{petId}")
    @RolesAllowed("user")
    public ApiResponse<List<CharacteristicResponse>> getPetCharacteristics(@PathParam("petId")Long petId) {
        Pet pet = petService.getPetById(petId);
        List<PetCharacteristic> characteristics = characteristicService.getAllLatestCharacteristics(pet);
        return ApiResponse.success(Convertor.convertToCharacteristicResponseList(characteristics), "获取特征信息成功");
    }

    /**
     * 获取特定特征类型的历史记录
     * @param request 历史查询请求
     * @return 特征信息列表
     */
    @POST
    @Path("/history")
    @RolesAllowed("user")
    public ApiResponse<List<CharacteristicResponse>> getCharacteristicHistory(@Valid CharacteristicHistoryRequest request) {
        // 从ThreadLocal中获取苹果用户ID
        Pet pet = petService.getPetById(request.getPetId());
        if(Objects.isNull(pet)) {
            return ApiResponse.error("宠物不存在");
        }
        List<PetCharacteristic> characteristics = characteristicService.getCharacteristicHistory(pet, request.getCharacteristicType());
        return ApiResponse.success(Convertor.convertToCharacteristicResponseList(characteristics), "获取特征历史信息成功");
    }
    
    /**
     * 获取所有可用的特征类型
     * @return 特征类型列表
     */
    @GET
    @Path("/types")
    public ApiResponse<PetCharacteristic.CharacteristicType[]> getCharacteristicTypes() {
        PetCharacteristic.CharacteristicType[] types = PetCharacteristic.CharacteristicType.values();
        return ApiResponse.success(types, "获取特征类型成功");
    }
}
