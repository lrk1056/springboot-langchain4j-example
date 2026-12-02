package com.lrk.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/** 走 SSE：官方 MCP Java SDK 的客户端。 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "openAiStreamingChatModel",
        tools = "sseTicketTools")
public interface SseTicketAssistant extends TicketAssistant {
}
