package zjx.freelancer.petcare.utils;

import java.util.List;
import java.util.stream.Collectors;

import zjx.freelancer.petcare.dto.CharacteristicResponse;
import zjx.freelancer.petcare.dto.ChatMessageResponse;
import zjx.freelancer.petcare.dto.DiagnosisSessionResponse;
import zjx.freelancer.petcare.entity.DiagnosisChat;
import zjx.freelancer.petcare.entity.DiagnosisSession;
import zjx.freelancer.petcare.entity.PetCharacteristic;

/**
 * 转换器
 */
public class Convertor {

    public static List<CharacteristicResponse> convertToCharacteristicResponseList(List<PetCharacteristic> characteristics) {
        return characteristics.stream().map(Convertor::convertToCharacteristicResponse).collect(Collectors.toList());
    }

    public static CharacteristicResponse convertToCharacteristicResponse(PetCharacteristic characteristic) {
        CharacteristicResponse response = new CharacteristicResponse();
        response.setId(characteristic.id);
        response.setPetId(characteristic.petId);
        response.setCharacteristicType(characteristic.characteristicType);
        response.setImageUrl(characteristic.imageUrl);
        response.setDiagnosisInfo(characteristic.diagnosisInfo);
        response.setRecordTime(characteristic.recordTime);
        response.setGmtCreate(characteristic.gmtCreate);
        response.setGmtModified(characteristic.gmtModified);
        return response;
    }

    /**
     * 将聊天实体转换为响应DTO
     * @param chat 聊天实体
     * @return 聊天响应DTO
     */
    public static ChatMessageResponse convertToChatResponse(DiagnosisChat chat) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(chat.msgId);
        response.setSessionId(chat.sessionId);
        response.setRole(chat.role);
        response.setContent(chat.content);
        response.setMessageType(chat.messageType);
        response.setMetadata(chat.metadata);
        response.setGmtCreate(chat.gmtCreate);
        response.setGmtModified(chat.gmtModified);
        return response;
    }

    /**
     * 将会话实体转换为响应DTO
     * @param session 会话实体
     * @return 会话响应DTO
     */
    public static DiagnosisSessionResponse convertToSessionResponse(DiagnosisSession session) {
        DiagnosisSessionResponse response = new DiagnosisSessionResponse();
        response.setId(session.id);
        response.setPetId(session.petId);
        response.setSessionId(session.sessionId);
        response.setTitle(session.title);
        response.setStatus(session.status);
        response.setGmtCreate(session.gmtCreate);
        response.setGmtModified(session.gmtModified);
        return response;
    }
}
