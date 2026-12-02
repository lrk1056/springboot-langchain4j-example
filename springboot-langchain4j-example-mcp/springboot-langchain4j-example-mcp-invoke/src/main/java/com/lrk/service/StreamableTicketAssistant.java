package com.lrk.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/** 走 streamable HTTP：LangChain4j 的 StreamableHttpMcpTransport。 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "openAiStreamingChatModel",
        tools = "streamableTicketTools")
public interface StreamableTicketAssistant extends TicketAssistant {
}
