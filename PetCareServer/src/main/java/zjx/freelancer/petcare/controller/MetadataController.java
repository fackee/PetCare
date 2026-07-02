package zjx.freelancer.petcare.controller;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.EnumItemDTO;
import zjx.freelancer.petcare.dto.MetadataResponse;
import zjx.freelancer.petcare.entity.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 元数据控制器
 * 提供客户端需要的所有枚举数据
 */
@Path("/api/metadata")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MetadataController {
    
    /**
     * 获取所有元数据
     * @return 所有枚举数据的打包响应
     */
    @GET
    public ApiResponse<MetadataResponse> getAllMetadata() {
        MetadataResponse response = new MetadataResponse();
        
        // 宠物类型
        response.setPetTypes(getPetTypes());
        
        // 性别
        response.setGenders(getGenders());
        
        // 疫苗类型（按宠物类型分组）
        response.setVaccineTypes(getVaccineTypes());
        
        // 驱虫类型
        response.setDewormingTypes(getDewormingTypes());
        
        // 体貌特征类型
        response.setCharacteristicTypes(getCharacteristicTypes());
        
        // 重要事件类型（按分类分组）
        response.setEventTypes(getEventTypes());
        
        return ApiResponse.success(response, "获取元数据成功");
    }
    
    /**
     * 获取宠物类型列表
     */
    @GET
    @Path("/pet-types")
    public ApiResponse<List<EnumItemDTO>> getPetTypesApi() {
        return ApiResponse.success(getPetTypes(), "获取宠物类型成功");
    }
    
    /**
     * 获取性别列表
     */
    @GET
    @Path("/genders")
    public ApiResponse<List<EnumItemDTO>> getGendersApi() {
        return ApiResponse.success(getGenders(), "获取性别列表成功");
    }
    
    /**
     * 获取疫苗类型列表
     * @param petType 可选，按宠物类型筛选（CAT/DOG）
     */
    @GET
    @Path("/vaccine-types")
    public ApiResponse<List<EnumItemDTO>> getVaccineTypesApi(
            @QueryParam("petType") String petType) {
        List<EnumItemDTO> vaccines;
        if (petType != null && !petType.isEmpty()) {
            vaccines = VaccineType.getByPetType(petType.toUpperCase()).stream()
                    .map(v -> new EnumItemDTO(v.name(), v.getDescription(), v.getTips(), v.getPetType(), null))
                    .collect(Collectors.toList());
        } else {
            vaccines = Arrays.stream(VaccineType.values())
                    .map(v -> new EnumItemDTO(v.name(), v.getDescription(), v.getTips(), v.getPetType(), null))
                    .collect(Collectors.toList());
        }
        return ApiResponse.success(vaccines, "获取疫苗类型成功");
    }
    
    /**
     * 获取驱虫类型列表
     */
    @GET
    @Path("/deworming-types")
    public ApiResponse<List<EnumItemDTO>> getDewormingTypesApi() {
        return ApiResponse.success(getDewormingTypes(), "获取驱虫类型成功");
    }
    
    /**
     * 获取体貌特征类型列表
     */
    @GET
    @Path("/characteristic-types")
    public ApiResponse<List<EnumItemDTO>> getCharacteristicTypesApi() {
        return ApiResponse.success(getCharacteristicTypes(), "获取体貌特征类型成功");
    }
    
    /**
     * 获取重要事件类型列表
     */
    @GET
    @Path("/event-types")
    public ApiResponse<Map<String, List<EnumItemDTO>>> getEventTypesApi() {
        return ApiResponse.success(getEventTypes(), "获取事件类型成功");
    }
    
    // ===== 私有方法 =====
    
    private List<EnumItemDTO> getPetTypes() {
        return Arrays.stream(Pet.PetType.values())
                .map(p -> new EnumItemDTO(p.name(), p.getDescription()))
                .collect(Collectors.toList());
    }
    
    private List<EnumItemDTO> getGenders() {
        return Arrays.stream(Pet.Gender.values())
                .map(g -> new EnumItemDTO(g.name(), g.getDescription()))
                .collect(Collectors.toList());
    }
    
    private Map<String, List<EnumItemDTO>> getVaccineTypes() {
        Map<String, List<EnumItemDTO>> result = new LinkedHashMap<>();
        
        // 猫疫苗
        result.put("CAT", VaccineType.getCatVaccines().stream()
                .map(v -> new EnumItemDTO(v.name(), v.getDescription(), v.getTips()))
                .collect(Collectors.toList()));
        
        // 狗疫苗
        result.put("DOG", VaccineType.getDogVaccines().stream()
                .map(v -> new EnumItemDTO(v.name(), v.getDescription(), v.getTips()))
                .collect(Collectors.toList()));
        
        return result;
    }
    
    private List<EnumItemDTO> getDewormingTypes() {
        return Arrays.stream(DewormingType.values())
                .map(d -> new EnumItemDTO(d.name(), d.getDescription(), d.getTips(), d.getCategory(), null))
                .collect(Collectors.toList());
    }
    
    private List<EnumItemDTO> getCharacteristicTypes() {
        return Arrays.stream(PetCharacteristic.CharacteristicType.values())
                .map(c -> new EnumItemDTO(c.name(), c.getDescription(), c.getTips(), null, c.getCoverImageUrl()))
                .collect(Collectors.toList());
    }
    
    private Map<String, List<EnumItemDTO>> getEventTypes() {
        // 按 category 分组
        return Arrays.stream(PetEventType.values())
                .collect(Collectors.groupingBy(
                        PetEventType::getCategory,
                        LinkedHashMap::new,
                        Collectors.mapping(
                                e -> new EnumItemDTO(e.name(), e.getDescription()),
                                Collectors.toList()
                        )
                ));
    }
}
