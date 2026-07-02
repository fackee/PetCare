package zjx.freelancer.petcare.service;

import dev.langchain4j.data.image.Image;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import zjx.freelancer.petcare.dto.CharacteristicRequest;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;
import zjx.freelancer.petcare.exception.NotFoundException;
import zjx.freelancer.petcare.service.llm.PetCharacteristicDoctor;
import zjx.freelancer.petcare.utils.PromptBuilder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宠物特征信息服务类
 * 处理宠物特征信息相关的业务逻辑
 */
@ApplicationScoped
public class CharacteristicService {
    
    @Inject
    PetService petService;

    @Inject
    PetCharacteristicDoctor petCharacteristicDoctor;
    
    /**
     * 创建新的特征信息记录
     * @param request 特征信息请求
     * @return 创建的特征信息响应
     */
    @Transactional
    public PetCharacteristic createCharacteristic(CharacteristicRequest request)  {
        // 验证宠物是否存在且属于该用户
        Pet pet = petService.getPetById(request.getPetId());
        if (pet == null) {
            throw new NotFoundException("宠物不存在");
        }
        String petInfo = PromptBuilder.buildPetInfo(pet);
        Pet.PetType petType = pet.getPetTypeEnum();
        PetCharacteristic.CharacteristicType characteristicType = PetCharacteristic.CharacteristicType.fromString(request.getCharacteristicType());
        Image image = new Image.Builder().url(request.getImageUrl()).build();
        final String diagnosis = petCharacteristicDoctor.analyze(petInfo,petType.getDescription(),characteristicType.getDescription(),image);
        // 创建特征信息记录
        PetCharacteristic characteristic = new PetCharacteristic();
        characteristic.petId = request.getPetId();
        characteristic.characteristicType = characteristicType.name();
        characteristic.imageUrl = request.getImageUrl();
        characteristic.diagnosisInfo = diagnosis;
        characteristic.recordTime = LocalDateTime.now();
        characteristic.persist();
        
        return characteristic;
    }
    
    /**
     * 获取用户的所有特征信息记录
     * @param pet 宠物
     * @return 特征信息列表
     */
    public List<PetCharacteristic> getAllLatestCharacteristics(Pet pet) {
        return PetCharacteristic.findLatestByTypeForPet(pet.id);
    }
    
    /**
     * 获取特定特征类型的历史记录
     * @param pet 宠物
     * @param characteristicType 特征类型
     * @return 特征信息列表
     */
    public List<PetCharacteristic> getCharacteristicHistory(Pet pet, String characteristicType) {
        PetCharacteristic.CharacteristicType type = PetCharacteristic.CharacteristicType.fromString(characteristicType);
        return PetCharacteristic.findAllByPetIdAndCharacteristicType(
                pet.id, type.name());
    }
    
    /**
     * 删除特征信息记录
     * @param characteristicId 特征信息ID
     */
    @Transactional
    public void deleteCharacteristic(Long characteristicId) {
        PetCharacteristic characteristic = PetCharacteristic.findById(characteristicId);
        if (characteristic == null) {
            throw new NotFoundException("特征信息不存在");
        }
        characteristic.isDeleted = true;
        characteristic.persist();
    }
}
