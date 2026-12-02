package com.lrk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 外部 MCP 服务客户端示例，同一套 Controller 验证 streamable、sse、stdio 三种传输。
 */
@SpringBootApplication
public class ExampleMcpClientInvokeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExampleMcpClientInvokeApplication.class, args);
    }

}
