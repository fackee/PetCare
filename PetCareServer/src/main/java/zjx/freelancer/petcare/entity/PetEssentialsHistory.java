package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 宠物重要事件记录实体类
 * 记录宠物的带时间线的事件信息，如洗澡、疫苗、驱虫等
 */
@Entity
@DynamicUpdate
@DynamicInsert
@Table(name = "pet_essentials_history")
@Data
public class PetEssentialsHistory extends PanacheEntity {

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;

    @NotNull(message = "宠物ID不能为空")
    @Column(name = "pet_id")
    public Long petId;
    
    @NotNull(message = "事件类型不能为空")
    @Column(name = "event_type")
    @Enumerated(EnumType.STRING)
    public PetEventType eventType;
    
    /**
     * 事件发生日期
     */
    @NotNull(message = "事件日期不能为空")
    @Column(name = "event_date")
    public LocalDate eventDate;
    
    /**
     * 事件名称/标题（可选，用于详细描述，如疫苗名称）
     */
    @Column(name = "event_name")
    public String eventName;
    
    /**
     * 备注信息
     */
    @Column(name = "remark")
    public String remark;
    
    /**
     * 下次提醒日期（可选，用于疫苗、驱虫等需要定期执行的事件）
     */
    @Column(name = "next_reminder_date")
    public LocalDate nextReminderDate;
    
    /**
     * 是否删除
     */
    @Column(name = "is_deleted")
    public Boolean isDeleted = false;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    public Long getId() {
        return id;
    }
    
    /**
     * 根据宠物ID查找所有历史记录
     */
    public static List<PetEssentialsHistory> findByPetId(Long petId) {
        return find("petId = ?1 and isDeleted = false order by eventDate desc", petId).list();
    }
    
    /**
     * 根据宠物ID和事件类型查找历史记录
     */
    public static List<PetEssentialsHistory> findByPetIdAndEventType(Long petId, PetEventType eventType) {
        return find("petId = ?1 and eventType = ?2 and isDeleted = false order by eventDate desc", 
                petId, eventType).list();
    }
    
    /**
     * 根据宠物ID和事件类型获取最近一条记录
     */
    public static PetEssentialsHistory findLatestByPetIdAndEventType(Long petId, PetEventType eventType) {
        return find("petId = ?1 and eventType = ?2 and isDeleted = false order by eventDate desc", 
                petId, eventType).firstResult();
    }
    
    /**
     * 根据宠物ID列表批量查询历史记录
     */
    public static List<PetEssentialsHistory> findByPetIds(List<Long> petIds) {
        return find("petId in ?1 and isDeleted = false order by eventDate desc", petIds).list();
    }
}
