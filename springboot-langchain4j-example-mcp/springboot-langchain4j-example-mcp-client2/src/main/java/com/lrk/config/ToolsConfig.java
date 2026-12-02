package com.lrk.config;

import com.lrk.service.RailwayTools;
import com.lrk.service.SseGateway;
import com.lrk.service.StdioGateway;
import com.lrk.service.StreamableHttpGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 给三个 {@code @AiService} 接口各配一份工具，工具内部指向对应的 MCP 传输。
 */
@Configuration
public class ToolsConfig {

    @Bean
    public RailwayTools streamableTicketTools(StreamableHttpGateway gateway) {
        return new RailwayTools(gateway);
    }

    @Bean
    public RailwayTools sseTicketTools(SseGateway gateway) {
        return new RailwayTools(gateway);
    }

    @Bean
    public RailwayTools stdioTicketTools(StdioGateway gateway) {
        return new RailwayTools(gateway);
    }
}
