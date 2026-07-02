package zjx.freelancer.petcare.service.llm.memory;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * SessionChatMemoryProvider
 *
 * @author zhujianxin04
 * @date 2025/11/3
 */
@Singleton
@Slf4j
public class SessionChatMemoryProvider implements ChatMemoryProvider {

    @Inject
    SessionMemoryStore sessionMemoryStore;

    @Override
    public ChatMemory get(Object memoryId) {
        return TokenWindowChatMemory.builder()
                .id(memoryId != null ? memoryId.toString() : "default")
                .chatMemoryStore(sessionMemoryStore)
                .maxTokens(16000, new OpenAiTokenCountEstimator("gpt-4")).build();
    }
}
