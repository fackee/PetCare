package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import lombok.Data;
import lombok.Getter;

/**
 * 宠物实体类
 * 对应数据库中的pet_basic_info表
 */
@Entity
@DynamicUpdate
@DynamicInsert
@Table(name = "pet_basic_info")
@Data
public class Pet extends PanacheEntity {
    
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity")
    public String userIdentity;
    
    @NotNull(message = "宠物类型不能为空")
    @Column(name = "pet_type")
    public String petType;
    
    @NotBlank(message = "宠物名称不能为空")
    @Column(name = "pet_name")
    public String petName;

    @Column(name = "avatar_url")
    public String avatarUrl;
    
    @Column(name = "birthday")
    public LocalDate birthday;
    
    @Column(name = "breed")
    public String breed;
    
    @Column(name = "gender")
    public String gender;
    
    /**
     * 是否绝育（true: 已绝育, false: 未绝育, null: 未知）
     */
    @Column(name = "is_sterilized")
    public Boolean isSterilized;
    
    @Column(name = "latest_temperature", precision = 4, scale = 1)
    public BigDecimal latestTemperature;

    @Column(name = "is_deleted")
    public Boolean isDeleted;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;

    public Long getId() {
        return id;
    }

    public Integer calculateAge(){
        if (birthday == null) return null;
        LocalDate now = LocalDate.now();
        int age = now.getYear() - birthday.getYear();
        if (now.getMonth().getValue() < birthday.getMonth().getValue() || 
            (now.getMonth().getValue() == birthday.getMonth().getValue() && 
             now.getDayOfMonth() < birthday.getDayOfMonth())) {
            age--;
        }
        return age;
    }
    
    // 宠物类型枚举
    public enum PetType {
        CAT("猫"), DOG("狗");

        @Getter
        private final String description;

        PetType(String description) {
            this.description = description;
        }
        
        public static PetType fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(petType -> petType.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid pet type: " + value));
        }
        
        public static boolean isValid(String value) {
            if (value == null) return false;
            return Stream.of(values())
                    .anyMatch(petType -> petType.name().equalsIgnoreCase(value));
        }
    }
    
    // 性别枚举
    public enum Gender {
        MALE("公"), 
        FEMALE("母");
        
        @Getter
        private final String description;
        
        Gender(String description) {
            this.description = description;
        }
        
        public static Gender fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(gender -> gender.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid gender: " + value));
        }
        
        public static boolean isValid(String value) {
            if (value == null) return false;
            return Stream.of(values())
                    .anyMatch(gender -> gender.name().equalsIgnoreCase(value));
        }
    }
    
    // 实体类转换方法
    public PetType getPetTypeEnum() {
        return PetType.fromString(this.petType);
    }
    
    public void setPetTypeEnum(PetType petType) {
        this.petType = petType != null ? petType.name() : null;
    }
    
    public Gender getGenderEnum() {
        return Gender.fromString(this.gender);
    }
    
    public void setGenderEnum(Gender gender) {
        this.gender = gender != null ? gender.name() : null;
    }
    
    // 验证方法
    public boolean isValidPetType() {
        return PetType.isValid(this.petType);
    }
    
    public boolean isValidGender() {
        return Gender.isValid(this.gender);
    }
    
    // 根据苹果用户ID查找宠物
    public static List<Pet> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false", userIdentity).list();
    }
    
    // 根据用户ID和宠物名称查找宠物
    public static Pet findByUserIdentityAndPetName(String userIdentity, String petName) {
        return find("userIdentity = ?1 and petName = ?2 and isDeleted = false", userIdentity, petName).firstResult();
    }
}
