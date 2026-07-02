package zjx.freelancer.petcare.utils;

import java.util.List;
import java.util.stream.Collectors;

import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;

/**
 * 提示词构建器
 */
public class PromptBuilder {
    
    public static String buildPetInfo(Pet pet) {
        return "宠物信息: " + pet.getPetName() + "，年龄: " + pet.calculateAge() + "，性别: " + pet.getGender() + "，品种: " + pet.getBreed();
    }

    public static String buildCharacteristicsInfo(List<PetCharacteristic> characteristics) {
        return "宠物特征信息: " + characteristics.stream().map(PetCharacteristic::getCharacteristicType).collect(Collectors.joining(","));
    }
}
