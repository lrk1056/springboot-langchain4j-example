package com.lrk.service;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.tool.ToolProvider;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 让模型自动使用 MCP 工具的示例。
 *
 * <p>与 {@code @AiService} 的声明式写法等价，这里用 {@link AiServices#builder(Class)} 编程式构建，
 * 并在第一次对话时创建后复用，避免每次请求都重新组装 AiService。</p>
 *
 * <p>{@link ToolProvider} 来自 {@link com.lrk.config.McpClientConfig}，
 * 它把 MCP 服务端的工具清单转换成本地工具，模型据此自动选择并调用。</p>
 */
@Service
public class McpAssistantService {

    @Resource
    private ChatModel chatModel;
    @Resource
    private ToolProvider mcpToolProvider;

    private final Object lock = new Object();

    private volatile Assistant assistant;

    public String chat(String userMessage) {
        return assistant().chat(userMessage);
    }

    private Assistant assistant() {
        Assistant current = assistant;
        if (current == null) {
            synchronized (lock) {
                current = assistant;
                if (current == null) {
                    current = AiServices.builder(Assistant.class)
                            .chatModel(chatModel)
                            .toolProvider(mcpToolProvider)
                            .build();
                    assistant = current;
                }
            }
        }
        return current;
    }

    public interface Assistant {
        @SystemMessage("""
                你是助手，可以调用 MCP 服务端提供的工具。
                回答前先判断是否需要工具：天气、时间、订单、算术问题必须调用对应工具。
                只能使用工具返回的数据，不要编造工具结果中没有出现的数值或状态。
                如果工具返回错误或未找到数据，如实告知用户。
                """)
        String chat(@UserMessage String userMessage);
    }
}
