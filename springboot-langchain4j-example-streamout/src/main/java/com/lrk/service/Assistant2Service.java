package com.lrk.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/**
 * 方式 2：使用注解处理 AiService 请求
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT, // 手动装配指定模型，可配置两种（自动、手动），默认自动
         chatModel = "openAiChatModel" // 指定模型
//        chatModel = "ollamaChatModel"
)
public interface Assistant2Service {

    String chat(String userMessage);

}
