package zjx.freelancer.petcare.dto;

import lombok.Getter;

/**
 * PetInfoWrapper 类描述
 *
 * @author zhujianxin04
 * @date 2025/11/3
 */
@Getter
public class PetInfoWrapper {
    final String petInfo;
    final String petCharacteristicInfo;

    public PetInfoWrapper(String petInfo, String petCharacteristicInfo) {
        this.petInfo = petInfo;
        this.petCharacteristicInfo = petCharacteristicInfo;
    }
}
