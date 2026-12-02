package com.lrk.service;

import dev.langchain4j.service.TokenStream;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 按传输方式挑一个 {@code @AiService} 实例，提示词和工具定义共用一份。
 */
@Service
public class AiChatService {

    private final Map<String, TicketAssistant> assistants = new LinkedHashMap<>();

    public AiChatService(StreamableTicketAssistant streamable,
                         SseTicketAssistant sse,
                         StdioTicketAssistant stdio) {
        assistants.put("streamable-http", streamable);
        assistants.put("sse", sse);
        assistants.put("stdio", stdio);
    }

    /** 回调式流式，交给 SseEmitter。 */
    public TokenStream chat(String transport, String question) {
        return assistant(transport).ask(question);
    }

    /** 响应式流式，直接返回 Flux。 */
    public Flux<String> chatFlux(String transport, String question) {
        return assistant(transport).askFlux(question);
    }

    private TicketAssistant assistant(String transport) {
        TicketAssistant assistant = assistants.get(transport);
        if (assistant == null && "streamable".equalsIgnoreCase(transport)) {
            assistant = assistants.get("streamable-http");
        }
        if (assistant == null) {
            throw new IllegalArgumentException("不支持的传输方式：" + transport + "，可选：" + assistants.keySet());
        }
        return assistant;
    }
}
