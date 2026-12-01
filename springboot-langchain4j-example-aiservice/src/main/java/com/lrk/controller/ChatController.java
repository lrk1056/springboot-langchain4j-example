package com.lrk.controller;

import com.lrk.service.Assistant2Service;
import com.lrk.service.AssistantService;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    @Resource
    private OpenAiChatModel openAiChatModel;
    @Resource
    private OllamaChatModel ollamaChatModel;

    @Autowired
    private AssistantService assistantService;

    @Autowired
    private Assistant2Service assistant2Service;

    @GetMapping("/openAiChat")
    public String openAiChatModel(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return openAiChatModel.chat(message);
    }

    @GetMapping("/ollamaChat")
    public String ollamaChatModel(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return ollamaChatModel.chat(message);
    }

    /**
     * 接口方式配置 AiService
     */
    @GetMapping("/assistantServiceChat")
    public String assistantServiceChat(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return assistantService.chat(message);
    }

    /**
     * 注解方式配置 AiService
     */
    @GetMapping("/assistant2ServiceChat")
    public String assistant2ServiceChat(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return assistant2Service.chat(message);
    }

}