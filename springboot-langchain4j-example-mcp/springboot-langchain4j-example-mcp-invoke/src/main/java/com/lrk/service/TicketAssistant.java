package com.lrk.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * 查票助手的公共定义。三个子接口只差在 {@code @AiService} 绑定的工具，
 * 也就是用哪条传输方式调 MCP。
 *
 * <p>同一套提示词提供两种流式返回：{@link TokenStream} 用回调，{@link Flux} 交给响应式链路。</p>
 */
public interface TicketAssistant {

    String SYSTEM_PROMPT = """
            你是 12306 出行助手，只能依据工具返回的数据回答。
            回答车次数量时按这个顺序调用工具：
            1. currentDate 取今天的日期；
            2. stationCodes 把用户说的城市换成站码，多个站用 | 分隔；
            3. tickets 查票，用户说“高铁”时 trainFilterFlags 传 G；
            4. 用返回结果里的车次统计数量，先给数量，再列 3 到 5 条代表性车次。
            日期一律用 yyyy-MM-dd，不要编造工具没有返回的信息。
            """;

    @SystemMessage(SYSTEM_PROMPT)
    TokenStream ask(@UserMessage String question);

    @SystemMessage(SYSTEM_PROMPT)
    Flux<String> askFlux(@UserMessage String question);
}
