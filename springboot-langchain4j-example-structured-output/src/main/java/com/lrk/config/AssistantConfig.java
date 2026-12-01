package com.lrk.config;

import com.lrk.service.AssistantService;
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

    @Bean
    public AssistantService assistantService() {
        AssistantService assistantService = AiServices.create(AssistantService.class, openAiChatModel);
//        AssistantService assistantService = AiServices.create(AssistantService.class, ollamaChatModel);
        return assistantService;
    }

}
