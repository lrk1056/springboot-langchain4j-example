package com.lrk.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT, // 手动装配模式，手动指定模型
        streamingChatModel = "openAiStreamingChatModel"
)
public interface TravelAssistantService {

    /**
     * --- 场景1: 简单问答 ---
     * 注意：由于只有一个参数，@UserMessage 注解可以省略，框架会自动将参数视为用户消息
     */
    @SystemMessage("你是一位专业的旅游顾问，请用专业、热情的语气回答问题。")
    Flux<String> chat(String userMessage);

    /**
     * --- 场景2: 结构化评价分析 (使用 {{it}} 占位符) ---
     * 注解 @UserMessage，并通过 {{it}} 指定用户输入的位置
     */
    @UserMessage("分析以下旅游评价的正面或负面情感：\n\n评价：{{it}}")
    Flux<String> analyzeSentiment(String review);

    /**
     * --- 场景3: 动态定制行程单 (使用 @V 注入多参数) ---
     * 使用 @UserMessage 明确指定用户输入是问题部分，并用 @V 注入其他变量
     */
    @SystemMessage("你是一个旅行社的智能行程规划系统。")
    @UserMessage("根据以下目的地：{{destination}}，天数：{{days}}，偏好：{{preference}}，生成一份详细的旅行计划。")
    Flux<String> planTrip(@V("destination") String destination, @V("days") int days, @V("preference") String preference);
}
