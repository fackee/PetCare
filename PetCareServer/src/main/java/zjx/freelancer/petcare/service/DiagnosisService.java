package zjx.freelancer.petcare.service;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;

import zjx.freelancer.petcare.dto.ChatMessageRequest;
import zjx.freelancer.petcare.dto.ChatMessageResponse;
import zjx.freelancer.petcare.dto.DiagnosisSessionResponse;
import zjx.freelancer.petcare.dto.PetInfoWrapper;
import zjx.freelancer.petcare.entity.DiagnosisChat;
import zjx.freelancer.petcare.entity.DiagnosisSession;
import zjx.freelancer.petcare.entity.Pet;
import zjx.freelancer.petcare.entity.PetCharacteristic;
import zjx.freelancer.petcare.exception.NotFoundException;
import zjx.freelancer.petcare.filter.UserContext;
import zjx.freelancer.petcare.service.llm.PetDiagnosisDoctor;
import zjx.freelancer.petcare.utils.PromptBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 诊断服务类
 * 处理诊断会话和聊天相关的业务逻辑
 */
@ApplicationScoped
public class DiagnosisService {
    
    @Inject
    PetService petService;

    @Inject
    CharacteristicService characteristicService;

    @Inject
    PetDiagnosisDoctor petDiagnosisDoctor;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建诊断会话
     * @return 创建的会话响应
     */
    @Transactional
    public DiagnosisSession createSession() {
        // 验证宠物是否存在
        String userId = UserContext.getCurrentUserIdentity();
        Pet pet = petService.getPetByUserId(userId);
        if (pet == null) {
            throw new NotFoundException("宠物不存在");
        }
        
        // 生成会话ID
        String sessionId = UUID.randomUUID().toString();
        
        // 创建诊断会话
        DiagnosisSession session = new DiagnosisSession();
        session.sessionId = sessionId;
        session.petId = pet.id;
        session.title = "宠物健康诊断 - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        session.setStatusEnum(DiagnosisSession.SessionStatus.ACTIVE);
        session.persist();
        
        return session;
    }
    
    /**
     * 获取用户的诊断会话列表
     * @param petId 宠物ID
     * @return 会话列表
     */
    public List<DiagnosisSession> getPetSessions(Long petId) {
        return DiagnosisSession.findByPetId(petId);
    }
    
    /**
     * 根据会话ID获取会话详情
     * @param sessionId 会话ID
     * @return 会话详情
     */
    public DiagnosisSession getSessionById(String sessionId) {
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        return session;
    }
    
    /**
     * 获取会话的聊天记录
     * @param sessionId 会话ID
     * @return 聊天记录列表
     */
    @Transactional
    public List<DiagnosisChat> getSessionChats(String sessionId) {
        // 验证会话是否存在且属于用户
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        
        return DiagnosisChat.findBySessionId(sessionId);
    }
    
    /**
     * 保存用户消息
     * @param request 消息请求
     */
    @Transactional
    public DiagnosisChat saveUserMessage(ChatMessageRequest request) {
        // 验证会话是否存在且属于用户
        DiagnosisSession session = DiagnosisSession.findBySessionId(request.getSessionId());
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        DiagnosisChat.MessageType messageType = DiagnosisChat.MessageType.valueOf(request.getMessageType());
        // 保存用户消息
        DiagnosisChat userChat = new DiagnosisChat();
        userChat.sessionId = request.getSessionId();
        userChat.msgId = UUID.randomUUID().toString();
        userChat.setRoleEnum(DiagnosisChat.ChatRole.USER);
        Map<String,String> content = new HashMap<>();
        if(StringUtils.isNotEmpty(request.getContent())){
            content.put(DiagnosisChat.MessageType.TEXT.name(),request.getContent());
        }
        if(StringUtils.isNotEmpty(request.getImageUrl())){
            content.put(DiagnosisChat.MessageType.IMAGE.name(),request.getImageUrl());
        }
        if(StringUtils.isNotEmpty(request.getVideoUrl())){
            content.put(DiagnosisChat.MessageType.VIDEO.name(),request.getVideoUrl());
        }
        if(StringUtils.isNotEmpty(request.getVoiceUrl())){
            content.put(DiagnosisChat.MessageType.AUDIO.name(),request.getVoiceUrl());
        }
        try {
            userChat.content = objectMapper.writeValueAsString(content);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        userChat.messageType = messageType.name();
        if(StringUtils.isNotEmpty(request.getMetadata())){
            userChat.metadata = request.getMetadata();
        }
        userChat.persist();
        return userChat;
    }
    
    /**
     * 保存AI响应消息
     * @param sessionId 会话ID
     * @param content AI响应内容
     */
    @Transactional
    public void saveAiMessage(String sessionId, String content, String imageUrl,String replyMsgId) {
        // 验证会话是否存在且属于用户
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        DiagnosisChat.MessageType messageType = StringUtils.isNotEmpty(imageUrl) ? DiagnosisChat.MessageType.IMAGE :  DiagnosisChat.MessageType.TEXT;
        // 保存AI消息
        DiagnosisChat aiChat = new DiagnosisChat();
        aiChat.sessionId = sessionId;
        aiChat.msgId = UUID.randomUUID().toString();
        aiChat.replyMsgId = replyMsgId;
        aiChat.setRoleEnum(DiagnosisChat.ChatRole.AI);
        Map<String,Object> contentMap = Maps.newHashMap();
        if(StringUtils.isNotEmpty(imageUrl)){
            contentMap.put(DiagnosisChat.MessageType.IMAGE.name(), imageUrl);
        }
        if(StringUtils.isNotEmpty(content)){
            contentMap.put(DiagnosisChat.MessageType.TEXT.name(), content);
        }
        try {
            aiChat.content = objectMapper.writeValueAsString(contentMap);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化AI响应内容失败", e);
        }
        aiChat.messageType = messageType.name();
        aiChat.persist();
    }

    /**
     * 处理用户消息并调用AI
     * @param request 消息请求
     * @return 用户消息响应
     */
    public Multi<String> processUserMessage(ChatMessageRequest request) {
        // 保存用户消息
        // saveUserMessage(request);
        
        // 使用Uni在worker线程上执行阻塞的数据库操作
        // 通过self注入的代理调用，确保CDI拦截器（@Transactional和@ActivateRequestContext）生效
        return Uni.createFrom().item(() -> {
            // 在worker线程上执行阻塞操作，激活请求上下文和事务
            return loadPetInfo(request.getPetId());
        })
        .runSubscriptionOn(Infrastructure.getDefaultWorkerPool())
        .toMulti()
                .flatMap(wrapper -> {
                    // 在事件循环线程上调用AI诊断（非阻塞操作）
                    return petDiagnosisDoctor.diagnoseChat(request.getSessionId(),wrapper.getPetInfo(), wrapper.getPetCharacteristicInfo(), request.getContent());
                });
    }
    
    /**
     * 加载宠物信息（在worker线程上执行，需要激活请求上下文和事务）
     * @param petId 宠物ID
     * @return 宠物信息包装对象
     */
    @Transactional
    @ActivateRequestContext
    PetInfoWrapper loadPetInfo(Long petId) {
        // 在worker线程上执行阻塞操作
        Pet pet = petService.getPetById(petId);
        List<PetCharacteristic> petCharacteristicList = characteristicService.getAllLatestCharacteristics(pet);
        final String petInfo = PromptBuilder.buildPetInfo(pet);
        final String petCharacteristicInfo = PromptBuilder.buildCharacteristicsInfo(petCharacteristicList);
        
        // 返回包含petInfo和petCharacteristicInfo的包装对象
        return new PetInfoWrapper(petInfo, petCharacteristicInfo);
    }
    
    /**
     * 完成会话
     * @param sessionId 会话ID
     */
    @Transactional
    public void completeSession(String sessionId) {
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        
        session.setStatusEnum(DiagnosisSession.SessionStatus.COMPLETED);
        session.persist();
    }
    
    /**
     * 取消会话
     * @param sessionId 会话ID
     */
    @Transactional
    public void cancelSession(String sessionId) {
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        
        session.setStatusEnum(DiagnosisSession.SessionStatus.CANCELLED);
        session.persist();
    }
    
    /**
     * 删除会话
     * @param sessionId 会话ID
     */
    @Transactional
    public void deleteSession(String sessionId) {
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        // 删除会话
        session.setStatusEnum(DiagnosisSession.SessionStatus.DELETED);
        session.persist();
    }

    /**
     * 删除会话
     * @param sessionId 会话ID
     */
    @Transactional
    public long deleteSessionChats(String sessionId) {
        DiagnosisSession session = DiagnosisSession.findBySessionId(sessionId);
        if (session == null) {
            throw new NotFoundException("会话不存在");
        }
        return DiagnosisChat.deleteBySessionId(sessionId);
    }
    /**
     * 删除会话
     * @param diagnosisChats 会话
     */
    @Transactional
    public void saveChats(List<DiagnosisChat> diagnosisChats) {
        DiagnosisChat.persist(diagnosisChats);
    }
}
