package com.lrk.config;

import com.lrk.service.AssistantService;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AssistantConfig {

    @Autowired
    private OpenAiChatModel openAiChatModel;
    @Autowired
    private OllamaChatModel ollamaChatModel;
    @Autowired
    private RedisChatMemoryProp redisChatMemoryProp;

    @Bean
    public AssistantService assistantService() {
        AssistantService assistantService = AiServices.create(AssistantService.class, openAiChatModel);
//        AssistantService assistantService = AiServices.create(AssistantService.class, ollamaChatModel);
        return assistantService;
    }


    /**
     * redis会话存储
     */
    @Bean
    public RedisChatMemoryStore redisChatMemoryStore() {
        var builder = RedisChatMemoryStore.builder()
                .host(redisChatMemoryProp.getHost())
                .port(redisChatMemoryProp.getPort())
                .ttl(redisChatMemoryProp.getTtlSeconds());
        if (redisChatMemoryProp.getPassword() != null && !redisChatMemoryProp.getPassword().isBlank()) {
            builder.password(redisChatMemoryProp.getPassword());
            // Redis 6+ ACL 可再加 .user("default")
        }
        return builder.build();
    }

    /**
     * 会话存储提供器
     */
    @Bean
    public ChatMemoryProvider memoryChatMemoryProvider(RedisChatMemoryStore redisChatMemoryStore) {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)  // 记忆id 会话隔离用
                .chatMemoryStore(redisChatMemoryStore)  // redis会话存储
                .maxMessages(20)   // 窗口大小，可按需调整
                .build();
    }

}
