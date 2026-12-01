package com.lrk.controller;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    @Resource
    private OpenAiChatModel openAiChatModel;
    @Resource
    private OllamaChatModel ollamaChatModel;

    @GetMapping("/openAiChat")
    public String openAiChatModel(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return openAiChatModel.chat(message);
    }

    @GetMapping("/ollamaChat")
    public String ollamaChatModel(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return ollamaChatModel.chat(message);
    }

}