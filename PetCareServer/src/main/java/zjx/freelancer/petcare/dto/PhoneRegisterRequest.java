package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 阿里云一键注册请求 DTO（携带宠物信息）
 */
@Data
public class PhoneRegisterRequest {

    @NotBlank(message = "accessToken 不能为空")
    private String accessToken;

    private String avatarUrl;

    @NotNull(message = "宠物类型不能为空")
    private String petType;

    @NotBlank(message = "宠物名称不能为空")
    private String petName;

    private LocalDate birthday;

    private String breed;

    private String gender;

    /**
     * 是否绝育（true: 已绝育, false: 未绝育）
     */
    private Boolean isSterilized;

    // === 疫苗信息（可选） ===
    private String vaccineName;
    private LocalDate lastVaccinationDate;

    // === 驱虫信息（可选） ===
    private String dewormingType;
    private LocalDate lastDewormingDate;
}
