/**
 * 宠物特征信息实体类
 * 对应数据库中的pet_characteristics表
 */
package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

/**
 * 宠物特征信息实体类
 * 对应数据库中的pet_characteristics表
 */
@Entity
@Table(name = "pet_characteristics")
@DynamicUpdate
@DynamicInsert
@Data
public class PetCharacteristic extends PanacheEntity {
    
    @NotNull(message = "宠物ID不能为空")
    @Column(name = "pet_id", nullable = false)
    public Long petId;
    
    @NotNull(message = "特征类型不能为空")
    @Column(name = "characteristic_type", nullable = false)
    public String characteristicType;
    
    @Column(name = "image_url", length = 500)
    public String imageUrl;
    
    @Column(name = "diagnosis_info", columnDefinition = "TEXT")
    public String diagnosisInfo;

    @Column(name = "is_deleted", nullable = false)
    public Boolean isDeleted;
    
    @NotNull(message = "记录时间不能为空")
    @Column(name = "record_time", nullable = false)
    public LocalDateTime recordTime;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;

    public Long getId() {
        return id;
    }
    
    // 特征类型枚举
    public enum CharacteristicType {
        HAIR("毛发", "观察毛发状态有助于诊断皮肤病、营养不良、寄生虫感染等健康问题", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png"),
        STOOL("便便", "便便形态、颜色、气味是判断消化系统健康、寄生虫感染、饮食问题的重要指标", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png"),
        EYE("眼角", "眼角分泌物、红肿、流泪等症状可帮助诊断眼部感染、过敏反应、全身性疾病", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png"),
        NOSE("鼻子", "鼻子的湿润度、颜色、分泌物变化可反映呼吸道疾病、过敏、感染等健康状态", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png"),
        EAR("耳朵", "耳道分泌物、异味、瘙痒等症状有助于诊断耳部感染、螨虫、过敏等疾病", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png"),
        OTHER("其他", "记录其他异常症状，为全面健康评估和疾病诊断提供重要参考信息", "https://pet-care-app.oss-cn-shanghai.aliyuncs.com/c_noise.png");
        

        @Getter
        private final String description;

        @Getter
        private final String tips;

        @Getter
        private final String coverImageUrl;
        
        CharacteristicType(String description, String tips, String coverImageUrl) {
            this.description = description;
            this.tips = tips;
            this.coverImageUrl = coverImageUrl;
        }
        
        public static CharacteristicType fromString(String value) {
            if (value == null) return null;
            return Stream.of(values())
                    .filter(type -> type.name().equalsIgnoreCase(value))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid characteristic type: " + value));
        }
        
        public static boolean isValid(String value) {
            if (value == null) return false;
            return Stream.of(values())
                    .anyMatch(type -> type.name().equalsIgnoreCase(value));
        }
    }
    
    // 实体类转换方法
    public CharacteristicType getCharacteristicTypeEnum() {
        return CharacteristicType.fromString(this.characteristicType);
    }
    
    public void setCharacteristicTypeEnum(CharacteristicType characteristicType) {
        this.characteristicType = characteristicType != null ? characteristicType.name() : null;
    }
    
    // 验证方法
    public boolean isValidCharacteristicType() {
        return CharacteristicType.isValid(this.characteristicType);
    }

    public static List<PetCharacteristic> findByPetIds(List<Long> petIds) {
        return find("petId in ?1", petIds).list();
    }
    
    // 根据用户ID、宠物名称和特征类型查找特征信息
    public static List<PetCharacteristic> findAllByPetIdAndCharacteristicType(
            Long petId, String characteristicType) {
        return find("petId = ?1 and characteristicType = ?2 order by recordTime desc", 
                   petId, characteristicType).list();
    }

        // 根据用户ID、宠物名称和特征类型查找特征信息
    public static PetCharacteristic findLatestByPetIdAndCharacteristicType(
            Long petId, String characteristicType) {
        return find("petId = ?1 and characteristicType = ?2 order by recordTime desc limit 1", 
                   petId, characteristicType).firstResult();
    }
    
    // 获取每种类型的最新记录
    public static List<PetCharacteristic> findLatestByTypeForPet(Long petId) {
        return getEntityManager()
                .createQuery("""
                    SELECT pc FROM PetCharacteristic pc
                    WHERE pc.petId = :petId 
                    AND pc.recordTime = (
                        SELECT MAX(pc2.recordTime) 
                        FROM PetCharacteristic pc2 
                        WHERE pc2.petId = :petId 
                        AND pc2.characteristicType = pc.characteristicType
                    )
                    ORDER BY pc.characteristicType
                    """, PetCharacteristic.class)
                .setParameter("petId", petId)
                .getResultList();
    }
}
