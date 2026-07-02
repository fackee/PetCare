package zjx.freelancer.petcare.utils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;

/**
 * 默认特征
 */
public class DefaultCharacteristics {

    /**
     * 获取所有类型的默认特征
     */
    public static List<PetCharacteristic> getDefaultCharacteristics(Pet pet) {
        return Arrays.stream(PetCharacteristic.CharacteristicType.values())
            .map(type -> getDefaultCharacteristic(pet, type))
            .toList();
    }
    
    /**
     * 获取单个类型的默认特征
     */
    public static PetCharacteristic getDefaultCharacteristic(Pet pet, PetCharacteristic.CharacteristicType type) {
        PetCharacteristic characteristic = new PetCharacteristic();
        characteristic.id = -1L;
        characteristic.petId = pet.id;
        characteristic.characteristicType = type.name();
        characteristic.imageUrl = type.getCoverImageUrl();
        characteristic.diagnosisInfo = type.getTips();
        characteristic.recordTime = LocalDateTime.now();
        return characteristic;
    }
}