package com.lrk.prompt;

import dev.langchain4j.community.mcp.server.Prompt;
import dev.langchain4j.community.mcp.server.PromptArg;
import dev.langchain4j.community.mcp.server.PromptMessage;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MCP 提示词示例：客户端通过 prompts/list 和 prompts/get 复用服务端维护的提示词模板。
 */
@Component
public class AssistantPrompt {

    @Prompt(name = "weather-report", description = "生成指定城市的天气播报文案")
    public List<PromptMessage> weatherReport(
            @PromptArg(name = "city", description = "城市名称，例如 北京", required = true) String city,
            @PromptArg(name = "audience", description = "目标听众：通勤族 / 游客 / 老人，默认通勤族") String audience
    ) {
        String target = (audience == null || audience.isBlank()) ? "通勤族" : audience;
        return List.of(PromptMessage.user("""
                请先调用 getWeather 工具查询%s的天气，再为%s写一段 80 字以内的天气播报。
                要求：只使用工具返回的温度、湿度、风力和天气现象，不要编造数据；语气自然，结尾给出出行建议。
                """.formatted(city, target)));
    }

    @Prompt(name = "order-followup", description = "根据订单号生成客服跟进话术")
    public List<PromptMessage> orderFollowup(
            @PromptArg(name = "orderId", description = "订单号，例如 A1001", required = true) String orderId
    ) {
        return List.of(PromptMessage.user("""
                请调用 queryOrder 工具查询订单 %s 的状态，然后生成一段客服跟进话术：
                先说明订单当前状态，再给出下一步建议。不要编造工具未返回的信息。
                """.formatted(orderId)));
    }
}
