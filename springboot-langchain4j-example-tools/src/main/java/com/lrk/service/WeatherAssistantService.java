package com.lrk.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
        tools = {"weatherTool"}     // 指定工具
//        toolArgumentsErrorHandler = "ToolArgumentsErrorHandler",  //  工具参数错误处理
//        toolExecutionErrorHandler = "ToolExecutionErrorHandler"   //  工具执行错误处理
)
public interface WeatherAssistantService {

    @SystemMessage("""
            你是天气助手。用户询问某地天气时，必须调用 getWeather 工具获取数据，
            再基于工具返回结果用中文简洁回答；不要编造未在工具结果中出现的数值。
            """)
    String chat(String userMessage);

}
