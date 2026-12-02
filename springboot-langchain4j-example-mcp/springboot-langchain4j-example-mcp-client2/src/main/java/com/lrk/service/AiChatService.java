package com.lrk.service;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.TokenStream;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 按传输方式组装 AiService：同一份提示词和工具定义，底层换成选中的 MCP 客户端。
 *
 * <p>模型走 DashScope 的 OpenAI 兼容模式，密钥在请求时才读环境变量，
 * 没配也不影响应用启动，只是调用聊天接口时返回明确的错误。</p>
 */
@Service
public class AiChatService {

    private static final String BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private static final String MODEL_NAME = "qwen3.7-plus";
    private static final String API_KEY_ENV = "AI_DASHSCOPE_API_KEY";

    private final Map<String, McpGateway> gateways = new LinkedHashMap<>();
    private final Map<String, TicketAssistant> assistants = new ConcurrentHashMap<>();

    private volatile StreamingChatModel streamingModel;

    public AiChatService(List<McpGateway> gatewayList) {
        for (McpGateway gateway : gatewayList) {
            gateways.put(gateway.transport(), gateway);
        }
    }

    /** 用指定传输方式发起一次流式问答。 */
    public TokenStream chat(String transport, String question) {
        return assistant(resolve(transport)).ask(question);
    }

    private TicketAssistant assistant(McpGateway gateway) {
        return assistants.computeIfAbsent(gateway.transport(),
                transport -> AiServices.builder(TicketAssistant.class)
                        .streamingChatModel(streamingModel())
                        .tools(new RailwayTools(gateway))
                        .build());
    }

    private StreamingChatModel streamingModel() {
        StreamingChatModel current = streamingModel;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (streamingModel == null) {
                String apiKey = System.getenv(API_KEY_ENV);
                if (apiKey == null || apiKey.isBlank()) {
                    throw new ExternalMcpException("ai", BASE_URL,
                            "未设置环境变量 " + API_KEY_ENV + "，AiService 无法调用模型", null);
                }
                streamingModel = OpenAiStreamingChatModel.builder()
                        .baseUrl(BASE_URL)
                        .apiKey(apiKey)
                        .modelName(MODEL_NAME)
                        .logRequests(true)
                        .logResponses(true)
                        .build();
            }
            return streamingModel;
        }
    }

    private McpGateway resolve(String transport) {
        McpGateway gateway = gateways.get(transport);
        if (gateway != null) {
            return gateway;
        }
        if ("streamable".equalsIgnoreCase(transport)) {
            return gateways.get("streamable-http");
        }
        throw new IllegalArgumentException("不支持的传输方式：" + transport + "，可选：" + gateways.keySet());
    }
}
