package com.lrk.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;

/**
 * 查票助手。工具由 {@link AiChatService} 在创建时绑到某一条传输链路上。
 */
public interface TicketAssistant {

    @SystemMessage("""
            你是 12306 出行助手，只能依据工具返回的数据回答。
            回答车次数量时按这个顺序调用工具：
            1. currentDate 取今天的日期；
            2. stationCodes 把用户说的城市换成站码，多个站用 | 分隔；
            3. tickets 查票，用户说“高铁”时 trainFilterFlags 传 G；
            4. 用返回结果里的车次统计数量，先给数量，再列 3 到 5 条代表性车次。
            日期一律用 yyyy-MM-dd，不要编造工具没有返回的信息。
            """)
    TokenStream ask(@UserMessage String question);
}
