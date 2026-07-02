package zjx.freelancer.petcare.service.llm.memory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import dev.langchain4j.data.message.*;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import io.quarkiverse.langchain4j.QuarkusJsonCodecFactory;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.PostConstruct;
import zjx.freelancer.petcare.dto.ChatMessageResponse;
import zjx.freelancer.petcare.entity.DiagnosisChat;
import zjx.freelancer.petcare.service.DiagnosisService;
import zjx.freelancer.petcare.utils.JsonUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * SessionMemory 类用于存储自定义的会话记忆信息。
 *
 * @author zhujianxin04
 * @date 2025/11/3
 */
@ApplicationScoped
@Slf4j
public class SessionMemoryStore implements ChatMemoryStore {

    @Inject
    DiagnosisService diagnosisService;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        if(Objects.isNull(memoryId)) {
            log.warn("memoryId is null, returning empty list");
            return List.of();
        }
        final String sessionId = memoryId.toString();
        List<DiagnosisChat> chatMessageResponses = diagnosisService.getSessionChats(sessionId);
        log.info("SessionMemoryStore.getMessages() - sessionId: {}, messageCount: {}", sessionId, chatMessageResponses.size());
        return chatMessageResponses.stream()
                .filter(Objects::nonNull)
                .map(this::convertToChatMessage)
                .toList();
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        log.info("SessionMemoryStore.updateMessages() called with memoryId: {}, messageCount: {}", memoryId, list.size());
        List<DiagnosisChat> diagnosisChats = list.stream()
                .map(chatMessage -> convertToDiagnosisChat(memoryId.toString(),chatMessage))
                .toList();
        diagnosisService.deleteSessionChats(memoryId.toString());
        diagnosisService.saveChats(diagnosisChats);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        long size = diagnosisService.deleteSessionChats(memoryId.toString());
        log.info("SessionMemoryStore.deleteMessages() called with memoryId: {}, messageCount: {}", memoryId , size);
    }

    private ChatMessage convertToChatMessage(DiagnosisChat diagnosisChat) {
        try {
            return QuarkusJsonCodecFactory.ObjectMapperHolder.MAPPER.readValue(diagnosisChat.content,ChatMessage.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private DiagnosisChat convertToDiagnosisChat(String sessionI,ChatMessage chatMessage) {
        DiagnosisChat diagnosisChat = new DiagnosisChat();
        diagnosisChat.sessionId = sessionI;
        diagnosisChat.msgId = UUID.randomUUID().toString();
        diagnosisChat.gmtCreate = LocalDateTime.now();
        diagnosisChat.gmtModified = LocalDateTime.now();
        diagnosisChat.metadata = "";
        try {
            diagnosisChat.content = QuarkusJsonCodecFactory.ObjectMapperHolder.MAPPER.writeValueAsString(chatMessage);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        if(chatMessage instanceof SystemMessage){
            diagnosisChat.role = DiagnosisChat.ChatRole.SYSTEM.name();
            diagnosisChat.messageType = DiagnosisChat.MessageType.TEXT.name();
        }else if(chatMessage instanceof UserMessage){
            diagnosisChat.role = DiagnosisChat.ChatRole.USER.name();
            List<Content> contents = ((UserMessage)chatMessage).contents();
            for(Content content : contents){
                if(content instanceof AudioContent){
                    diagnosisChat.messageType = DiagnosisChat.MessageType.AUDIO.name();
                    break;
                }
                if(content instanceof ImageContent){
                    diagnosisChat.messageType = DiagnosisChat.MessageType.IMAGE.name();
                    break;
                }
                if(content instanceof TextContent){
                    diagnosisChat.messageType = DiagnosisChat.MessageType.TEXT.name();
                    break;
                }
                if(content instanceof VideoContent){
                    diagnosisChat.messageType = DiagnosisChat.MessageType.VIDEO.name();
                    break;
                }
            }
        }else if(chatMessage instanceof AiMessage){
            diagnosisChat.role = DiagnosisChat.ChatRole.AI.name();
            diagnosisChat.messageType = DiagnosisChat.MessageType.TEXT.name();
        }
        return diagnosisChat;
    }
}
