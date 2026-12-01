package com.lrk.controller;

import dev.langchain4j.community.mcp.server.transport.McpHttpHandler;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * MCP Streamable HTTP 入口。
 *
 * <p>MCP 客户端向 {@code POST /mcp} 发送单条 JSON-RPC 消息，服务端同步返回一条 JSON 响应。
 * 非 POST 请求会由 {@link McpHttpHandler} 返回 405，符合无状态 Streamable HTTP 的约定。</p>
 *
 * <p>用 curl 验证：</p>
 * <pre>
 * curl -s http://localhost:8080/mcp \
 *   -H 'Content-Type: application/json' \
 *   -H 'Accept: application/json, text/event-stream' \
 *   -d '{"jsonrpc":"2.0","id":1,"method":"tools/list"}'
 * </pre>
 */
@RestController
public class McpController {

    @Resource
    private McpHttpHandler mcpHttpHandler;

    /**
     * 接收 HTTP 请求，处理 JSON-RPC，暴露工具
     */
    @RequestMapping(value = "/mcp", headers = "Accept=application/json, text/event-stream")
    public ResponseEntity<String> handle(HttpServletRequest request, @RequestBody(required = false) String body) {
        // mcp 处理请求
        McpHttpHandler.Response response = mcpHttpHandler.handle(request.getMethod(), request::getHeader, body);

        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        response.headers().forEach(headers::set);

        // 返回响应
        return ResponseEntity.status(response.statusCode())
                .headers(headers)
                .body(response.body());
    }
}
