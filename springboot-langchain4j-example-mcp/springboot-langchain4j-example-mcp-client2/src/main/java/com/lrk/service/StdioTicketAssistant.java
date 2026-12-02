package com.lrk.service;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

/** 走 stdio：应用自己拉起 npx -y 12306-mcp 子进程。 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        streamingChatModel = "openAiStreamingChatModel",
        tools = "stdioTicketTools")
public interface StdioTicketAssistant extends TicketAssistant {
}
