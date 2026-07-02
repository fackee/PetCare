package zjx.freelancer.petcare.entity;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 疫苗类型枚举
 * 猫/狗分别对应不同的疫苗类型
 */
@Getter
public enum VaccineType {
    
    // 猫疫苗
    CAT_TRIPLE("猫三联", "CAT", "预防猫瘟、猫鼻支、猫杯状病毒"),
    CAT_RABIES("猫狂犬", "CAT", "预防狂犬病"),
    CAT_FIP("猫传腹疫苗", "CAT", "预防猫传染性腹膜炎"),
    CAT_FELINE_LEUKEMIA("猫白血病疫苗", "CAT", "预防猫白血病病毒感染"),
    
    // 狗疫苗
    DOG_DOUBLE("犬二联", "DOG", "预防犬瘟热、犬细小病毒"),
    DOG_QUADRUPLE("犬四联", "DOG", "预防犬瘟热、犬细小、犬副流感、犬腺病毒"),
    DOG_SEXTUPLE("犬六联", "DOG", "预防犬瘟热、犬细小、犬副流感、犬腺病毒I型II型、犬钩端螺旋体"),
    DOG_OCTUPLE("犬八联", "DOG", "预防犬瘟热、犬细小、犬副流感、犬腺病毒I型II型、犬钩端螺旋体、犬冠状病毒"),
    DOG_RABIES("犬狂犬", "DOG", "预防狂犬病"),
    
    // 通用
    OTHER("其他疫苗", "ALL", "其他类型疫苗");
    
    private final String description;
    private final String petType; // CAT, DOG, ALL
    private final String tips;
    
    VaccineType(String description, String petType, String tips) {
        this.description = description;
        this.petType = petType;
        this.tips = tips;
    }
    
    /**
     * 根据宠物类型获取对应的疫苗列表
     */
    public static List<VaccineType> getByPetType(String petType) {
        return Arrays.stream(values())
                .filter(v -> v.petType.equals(petType) || v.petType.equals("ALL"))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取猫疫苗列表
     */
    public static List<VaccineType> getCatVaccines() {
        return getByPetType("CAT");
    }
    
    /**
     * 获取狗疫苗列表
     */
    public static List<VaccineType> getDogVaccines() {
        return getByPetType("DOG");
    }
    
    public static VaccineType fromString(String value) {
        if (value == null) return null;
        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid vaccine type: " + value));
    }
    
    public static boolean isValid(String value) {
        if (value == null) return false;
        return Stream.of(values())
                .anyMatch(type -> type.name().equalsIgnoreCase(value));
    }
}
