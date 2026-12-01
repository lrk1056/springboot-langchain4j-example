package com.lrk.controller;

import dev.langchain4j.mcp.client.McpApplicationErrorException;
import dev.langchain4j.mcp.client.McpException;
import lombok.extern.log4j.Log4j2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.net.ConnectException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 把 MCP 协议错误、参数错误转换成可读的 JSON，避免直接抛出堆栈。
 */
@Log4j2
@RestControllerAdvice
public class McpExceptionHandler {

    /** MCP/JSON-RPC 应用层错误，例如资源不存在、参数非法。 */
    @ExceptionHandler(McpException.class)
    public ResponseEntity<Map<String, Object>> handleMcpException(McpException e) {
        log.warn("MCP 调用失败：code={}, message={}", e.errorCode(), e.errorMessage());

        HttpStatus status = switch (e.errorCode()) {
            case -32600, -32602 -> HttpStatus.BAD_REQUEST;   // Invalid Request / Invalid params
            case -32002, -32601 -> HttpStatus.NOT_FOUND;     // Resource not found / Method not found
            default -> HttpStatus.BAD_GATEWAY;
        };

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "MCP_CALL_FAILED");
        body.put("jsonRpcErrorCode", e.errorCode());
        body.put("message", e.errorMessage());
        if (status == HttpStatus.BAD_GATEWAY) {
            body.put("hint", "请确认 mcp-server 已启动，且 mcp.server.url 指向正确的 /mcp 端点");
        }
        return ResponseEntity.status(status).body(body);
    }

    /** tools/call 里工具名不存在等由服务端返回的业务错误。 */
    @ExceptionHandler(McpApplicationErrorException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleMcpApplicationError(McpApplicationErrorException e) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "MCP_TOOL_ERROR");
        body.put("message", e.getMessage());
        return body;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleBadBody(HttpMessageNotReadableException e) {
        return Map.of("error", "INVALID_REQUEST_BODY", "message", "请求体必须是合法的 JSON 对象");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException e) {
        if (hasCause(e, ConnectException.class) || hasCause(e, IOException.class)) {
            log.warn("无法连接 MCP 服务端：{}", e.getMessage());
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("error", "MCP_SERVER_UNREACHABLE");
            body.put("message", "无法连接 MCP 服务端");
            body.put("hint", "请先启动 mcp-server（默认 http://localhost:8080），并确认 mcp.server.url 配置正确");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }

        log.error("请求处理失败", e);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", e.getClass().getSimpleName());
        body.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private boolean hasCause(Throwable error, Class<? extends Throwable> type) {
        Throwable current = error;
        while (current != null) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
