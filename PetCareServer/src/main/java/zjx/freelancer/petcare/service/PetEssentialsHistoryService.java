package zjx.freelancer.petcare.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import zjx.freelancer.petcare.dto.PetHistoryRequest;
import zjx.freelancer.petcare.entity.PetEventType;
import zjx.freelancer.petcare.entity.PetEssentialsHistory;

import java.time.LocalDate;
import java.util.List;

/**
 * 宠物重要事件记录服务类
 * 处理宠物重要事件记录相关的业务逻辑
 */
@ApplicationScoped
public class PetEssentialsHistoryService {
    
    /**
     * 创建宠物重要事件记录
     * @param request 记录请求
     * @return 创建的记录
     */
    @Transactional
    public PetEssentialsHistory createHistory(PetHistoryRequest request) {
        PetEssentialsHistory history = new PetEssentialsHistory();
        history.petId = request.getPetId();
        history.eventType = PetEventType.fromString(request.getEventType());
        history.eventDate = request.getEventDate();
        history.eventName = request.getEventName();
        history.remark = request.getRemark();
        history.nextReminderDate = request.getNextReminderDate();
        history.persist();
        return history;
    }
    
    /**
     * 创建宠物重要事件记录（直接使用参数）
     * @param petId 宠物ID
     * @param eventType 事件类型
     * @param eventDate 事件日期
     * @param eventName 事件名称
     * @param remark 备注
     * @return 创建的记录
     */
    @Transactional
    public PetEssentialsHistory createHistory(Long petId, PetEventType eventType, LocalDate eventDate, 
                                    String eventName, String remark) {
        PetEssentialsHistory history = new PetEssentialsHistory();
        history.petId = petId;
        history.eventType = eventType;
        history.eventDate = eventDate;
        history.eventName = eventName;
        history.remark = remark;
        history.persist();
        return history;
    }
    
    /**
     * 根据宠物ID获取所有记录
     * @param petId 宠物ID
     * @return 记录列表
     */
    public List<PetEssentialsHistory> getHistoriesByPetId(Long petId) {
        return PetEssentialsHistory.findByPetId(petId);
    }
    
    /**
     * 根据宠物ID和事件类型获取记录
     * @param petId 宠物ID
     * @param eventType 事件类型
     * @return 记录列表
     */
    public List<PetEssentialsHistory> getHistoriesByPetIdAndEventType(Long petId, String eventType) {
        PetEventType type = PetEventType.fromString(eventType);
        return PetEssentialsHistory.findByPetIdAndEventType(petId, type);
    }
    
    /**
     * 获取宠物某类型事件的最近一条记录
     * @param petId 宠物ID
     * @param eventType 事件类型
     * @return 最近的记录
     */
    public PetEssentialsHistory getLatestHistory(Long petId, String eventType) {
        PetEventType type = PetEventType.fromString(eventType);
        return PetEssentialsHistory.findLatestByPetIdAndEventType(petId, type);
    }
    
    /**
     * 根据ID获取记录
     * @param id 记录ID
     * @return 记录
     */
    public PetEssentialsHistory getHistoryById(Long id) {
        return PetEssentialsHistory.findById(id);
    }
    
    /**
     * 更新记录
     * @param id 记录ID
     * @param request 更新请求
     * @return 更新后的记录
     */
    @Transactional
    public PetEssentialsHistory updateHistory(Long id, PetHistoryRequest request) {
        PetEssentialsHistory history = PetEssentialsHistory.findById(id);
        if (history == null) {
            throw new RuntimeException("记录不存在");
        }
        history.eventType = PetEventType.fromString(request.getEventType());
        history.eventDate = request.getEventDate();
        history.eventName = request.getEventName();
        history.remark = request.getRemark();
        history.nextReminderDate = request.getNextReminderDate();
        return history;
    }
    
    /**
     * 删除记录（软删除）
     * @param id 记录ID
     */
    @Transactional
    public void deleteHistory(Long id) {
        PetEssentialsHistory history = PetEssentialsHistory.findById(id);
        if (history != null) {
            history.isDeleted = true;
        }
    }
}
