package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 宠物注册请求DTO
 */
@Data
public class PetRegistrationRequest extends AppleAuthRequest{
    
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
    
    /**
     * 疫苗名称
     */
    private String vaccineName;
    
    /**
     * 最近疫苗时间
     */
    private LocalDate lastVaccinationDate;
    
    // === 驱虫信息（可选） ===
    
    /**
     * 驱虫类型（如：体内驱虫、体外驱虫）
     */
    private String dewormingType;
    
    /**
     * 最近驱虫时间
     */
    private LocalDate lastDewormingDate;
}
