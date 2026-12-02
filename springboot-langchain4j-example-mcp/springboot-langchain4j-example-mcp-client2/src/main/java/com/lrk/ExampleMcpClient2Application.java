package com.lrk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 外部 MCP 服务客户端示例（第二种接入方式）。
 *
 * <p>对比 {@code springboot-langchain4j-example-mcp-client}：那一个是连接自己写的
 * MCP server，本模块连接 ModelScope 上的第三方 MCP 服务，并用同一套 Controller
 * 分别验证 Streamable HTTP 与 SSE 两种传输。</p>
 */
@SpringBootApplication
public class ExampleMcpClient2Application {

    public static void main(String[] args) {
        SpringApplication.run(ExampleMcpClient2Application.class, args);
    }

}
