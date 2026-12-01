package com.lrk.controller;

import com.lrk.service.Assistant2Service;
import com.lrk.service.AssistantChatMemoryService;
import com.lrk.service.AssistantFluxService;
import com.lrk.service.AssistantService;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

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
    @Autowired
    private AssistantFluxService assistantFluxService;
    @Autowired
    private AssistantChatMemoryService assistantChatMemoryService;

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
    @GetMapping("/aiServiceChat")
    public String aiServiceChat(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return assistantService.chat(message);
    }

    /**
     * 注解方式配置 AiService
     */
    @GetMapping("/aiServiceChat2")
    public String aiServiceChat2(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return assistant2Service.chat(message);
    }

    /**
     * 流式接口方式配置 AiService
     */
    @GetMapping(value = "/aiServiceFlaxChat", produces = "text/html;charset=utf-8")
    public Flux<String> aiServiceFlaxChat(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return assistantFluxService.chat(message);
    }


    /**
     * 聊天记忆
     */
    @RequestMapping(value = "/chatMemoryChat", produces = "text/html;charset=utf-8")
    public Flux<String> chatMemoryChat(String memoryId, String question) {
        return assistantChatMemoryService.chat(memoryId, question);
    }

}