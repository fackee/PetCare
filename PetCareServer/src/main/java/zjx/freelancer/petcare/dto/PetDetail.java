package zjx.freelancer.petcare.dto;

import java.util.List;

import lombok.Data;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;

/**
 * 宠物详情DTO
 * @author 朱剑鑫
 * @date 2025-10-21
 */
@Data
public class PetDetail {

    private Pet baseInfo;
    private List<PetCharacteristic> characteristics;
}
