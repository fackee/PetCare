package zjx.freelancer.petcare.service.llm.memory;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import io.quarkus.arc.Arc;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * SessionChatMemoryProviderSupplier
 *
 * @author zhujianxin04
 * @date 2025/11/3
 */
@Slf4j
public class SessionChatMemoryProviderSupplier implements Supplier<ChatMemoryProvider> {

    @Override
    public ChatMemoryProvider get() {
        // 从 CDI 容器获取 SessionChatMemoryProvider
        SessionChatMemoryProvider provider = Arc.container()
                .instance(SessionChatMemoryProvider.class)
                .orElse(null);
        
        if (provider == null) {
            log.error("Failed to get SessionChatMemoryProvider from CDI container!");
            throw new IllegalStateException("SessionChatMemoryProvider not found in CDI container");
        }
        return provider;
    }
}
