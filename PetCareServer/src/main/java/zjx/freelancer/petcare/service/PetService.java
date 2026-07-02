package zjx.freelancer.petcare.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import zjx.freelancer.petcare.dto.PetDetail;
import zjx.freelancer.petcare.dto.PetRegistrationRequest;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetEventType;
import zjx.freelancer.petcare.entity.User;
import zjx.freelancer.petcare.utils.DefaultCharacteristics;
import zjx.freelancer.petcare.entity.PetCharacteristic;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 宠物服务类
 * 处理宠物相关的业务逻辑
 */
@ApplicationScoped
public class PetService {
    
    @Inject
    PetEssentialsHistoryService petHistoryService;


    /**
     * 根据用户ID获取宠物详情列表
     * @param userIdentity 用户ID
     * @return 宠物详情列表
     */
    public List<PetDetail> getPetsDetailsByUserId(String userIdentity) {
        List<Pet> pets = getPetsByUserId(userIdentity);
        List<PetDetail> petsDetails = new ArrayList<>(pets.size());
        List<Long> petIds = pets.stream().map(Pet::getId).collect(Collectors.toList());
        List<PetCharacteristic> characteristics = PetCharacteristic.findByPetIds(petIds);
        Map<Long, List<PetCharacteristic>> characteristicMap = characteristics.stream().collect(Collectors.groupingBy(PetCharacteristic::getPetId));
        for (Pet pet : pets) {
            PetDetail petDetail = new PetDetail();
            petDetail.setBaseInfo(pet);
            petDetail.setCharacteristics(characteristicMap.getOrDefault(pet.getId(),DefaultCharacteristics.getDefaultCharacteristics(pet)));
            petsDetails.add(petDetail);
        }
        return petsDetails;
    }

    /**
     * 根据用户ID获取单个宠物（第一阶段：一个用户只有一只宠物）
     * @param userIdentity 用户ID
     * @return 用户的宠物，如果不存在返回null
     */
    public Pet getPetByUserId(String userIdentity) {
        List<Pet> pets = getPetsByUserId(userIdentity);
        return pets.isEmpty() ? null : pets.getFirst();
    }

    /**
     * 根据用户ID获取单个宠物详情（第一阶段：一个用户只有一只宠物）
     * @param userIdentity 用户ID
     * @return 用户宠物的详情，如果不存在返回null
     */
    public PetDetail getPetDetailByUserId(String userIdentity) {
        Pet pet = getPetByUserId(userIdentity);
        if (pet == null) {
            return null;
        }
        PetDetail petDetail = new PetDetail();
        petDetail.setBaseInfo(pet);
        
        // 获取每种类型的最新记录
        List<PetCharacteristic> latestCharacteristics = PetCharacteristic.findLatestByTypeForPet(pet.getId());
        
        // 将已有的特征按类型存储到 Map 中
        Map<String, PetCharacteristic> characteristicMap = latestCharacteristics.stream()
                .collect(Collectors.toMap(c -> c.characteristicType, c -> c));
        
        // 遍历所有类型，如果没有数据则使用默认值
        List<PetCharacteristic> result = Arrays.stream(PetCharacteristic.CharacteristicType.values())
                .map(type -> {
                    PetCharacteristic existing = characteristicMap.get(type.name());
                    if (existing != null) {
                        return existing;
                    }
                    // 使用默认值
                    return DefaultCharacteristics.getDefaultCharacteristic(pet, type);
                })
                .collect(Collectors.toList());
        
        petDetail.setCharacteristics(result);
        return petDetail;
    }
    
    
    /**
     * 为用户创建宠物
     * @param user 用户实体
     * @param petRequest 宠物注册请求
     * @return 创建的宠物实体
     * @throws RuntimeException 如果宠物名称已存在
     */
    @Transactional
    public Pet createPetForUser(User user, PetRegistrationRequest petRequest) {
        // 检查宠物名称是否已存在
        Pet existingPet = Pet.findByUserIdentityAndPetName(user.userIdentity, petRequest.getPetName());
        if (existingPet != null) {
            return existingPet;
        }
        
        // 创建新宠物
        Pet pet = new Pet();
        pet.userIdentity = user.userIdentity; // 使用苹果用户ID作为identity
        pet.petType = petRequest.getPetType();
        pet.petName = petRequest.getPetName();
        pet.birthday = petRequest.getBirthday();
        pet.breed = petRequest.getBreed();
        pet.gender = petRequest.getGender();
        pet.isSterilized = petRequest.getIsSterilized();
        pet.avatarUrl = petRequest.getAvatarUrl();
        pet.persist();
        
        // 初始化疫苗历史记录（如果提供了疫苗信息）
        if (petRequest.getLastVaccinationDate() != null) {
            petHistoryService.createHistory(
                pet.getId(),
                PetEventType.VACCINATION,
                petRequest.getLastVaccinationDate(),
                petRequest.getVaccineName(),
                null
            );
        }
        
        // 初始化驱虫历史记录（如果提供了驱虫信息）
        if (petRequest.getLastDewormingDate() != null) {
            petHistoryService.createHistory(
                pet.getId(),
                PetEventType.DEWORMING,
                petRequest.getLastDewormingDate(),
                petRequest.getDewormingType(),
                null
            );
        }
        
        return pet;
    }

    /**
     * 为用户创建宠物（来自手机号注册请求）
     */
    @Transactional
    public Pet createPetForUser(User user, zjx.freelancer.petcare.dto.PhoneRegisterRequest petRequest) {
        PetRegistrationRequest req = new PetRegistrationRequest();
        req.setIdentityToken("");
        req.setPetType(petRequest.getPetType());
        req.setPetName(petRequest.getPetName());
        req.setBirthday(petRequest.getBirthday());
        req.setBreed(petRequest.getBreed());
        req.setGender(petRequest.getGender());
        req.setIsSterilized(petRequest.getIsSterilized());
        req.setAvatarUrl(petRequest.getAvatarUrl());
        req.setVaccineName(petRequest.getVaccineName());
        req.setLastVaccinationDate(petRequest.getLastVaccinationDate());
        req.setDewormingType(petRequest.getDewormingType());
        req.setLastDewormingDate(petRequest.getLastDewormingDate());
        return createPetForUser(user, req);
    }
    
    /**
     * 根据用户ID获取所有宠物
     * @param userIdentity 用户ID
     * @return 宠物列表
     */
    public List<Pet> getPetsByUserId(String userIdentity) {
        return Pet.findByUserIdentity(userIdentity);
    }

    /**
     * 根据用户ID获取宠物
     * @param id 用户ID
     * @return 宠物列表
     */
    public Pet getPetById(Long id) {
        return Pet.findById(id);
    }
    
    /**
     * 根据用户ID和宠物名称获取宠物
     * @param userIdentity 用户ID
     * @param petName 宠物名称
     * @return 宠物实体，如果不存在返回null
     */
    public Pet findByUserIdAndPetName(String userIdentity, String petName) {
        return Pet.findByUserIdentityAndPetName(userIdentity, petName);
    }
    
    /**
     * 更新宠物信息
     * @param pet 宠物实体
     * @param petRequest 更新请求
     * @return 更新后的宠物实体
     */
    @Transactional
    public Pet updatePet(Pet pet, PetRegistrationRequest petRequest) {
        pet.petType = petRequest.getPetType();
        pet.petName = petRequest.getPetName();
        pet.birthday = petRequest.getBirthday();
        pet.breed = petRequest.getBreed();
        pet.gender = petRequest.getGender();
        pet.isSterilized = petRequest.getIsSterilized();
        pet.avatarUrl = petRequest.getAvatarUrl();
        return pet;
    }
    
    /**
     * 删除宠物
     * @param pet 宠物实体
     */
    @Transactional
    public void deletePet(Pet pet) {
        pet.isDeleted = true;
        pet.persist();
    }
}
