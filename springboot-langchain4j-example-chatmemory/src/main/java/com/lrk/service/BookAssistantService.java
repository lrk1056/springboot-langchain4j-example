package com.lrk.service;


import com.lrk.model.TopicBooks;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "openAiChatModel")
public interface BookAssistantService {

    @SystemMessage("你是一位资深图书推荐专家，只推荐真实存在的经典书籍。")
    @UserMessage("请根据主题「{{topic}}」推荐相关书籍。")
    TopicBooks recommendBooks(@V("topic") String topic);

}
