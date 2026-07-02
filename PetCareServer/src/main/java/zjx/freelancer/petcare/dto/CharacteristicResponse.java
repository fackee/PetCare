package zjx.freelancer.petcare.dto;

import zjx.freelancer.petcare.entity.PetCharacteristic;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 宠物特征信息响应DTO
 */
@Data
public class CharacteristicResponse {
    
    private Long id;
    private Long petId;
    private String petName;
    private String characteristicType;
    private String imageUrl;
    private String diagnosisInfo;
    private LocalDateTime recordTime;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
}
