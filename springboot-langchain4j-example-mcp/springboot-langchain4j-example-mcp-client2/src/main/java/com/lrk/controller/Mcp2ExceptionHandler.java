package com.lrk.controller;

import com.lrk.service.ExternalMcpException;
import dev.langchain4j.mcp.client.McpException;
import io.modelcontextprotocol.spec.McpError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 把两类 MCP 客户端（LangChain4j、官方 SDK）的异常统一转成可读 JSON。
 */
@RestControllerAdvice
public class Mcp2ExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(Mcp2ExceptionHandler.class);

    /** 连不上外部服务、初始化失败。 */
    @ExceptionHandler(ExternalMcpException.class)
    public ResponseEntity<Map<String, Object>> handleUnavailable(ExternalMcpException e) {
        log.warn("外部 MCP 服务不可用：transport={}, url={}, message={}",
                e.getTransport(), e.getUrl(), e.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "MCP_SERVER_UNREACHABLE");
        body.put("transport", e.getTransport());
        body.put("url", e.getUrl());
        body.put("message", e.getMessage());
        body.put("hint", "确认 mcp.external." + hintKey(e.getTransport()) + " 配置正确，stdio 方式还需确认命令在 PATH 中");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    private String hintKey(String transport) {
        return switch (transport) {
            case "sse" -> "sse-url";
            case "stdio" -> "stdio-command";
            default -> "streamable-url";
        };
    }

    /** LangChain4j 客户端侧的 JSON-RPC 错误。 */
    @ExceptionHandler(McpException.class)
    public ResponseEntity<Map<String, Object>> handleLangchain4jError(McpException e) {
        log.warn("LangChain4j MCP 调用失败：code={}, message={}", e.errorCode(), e.errorMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "MCP_CALL_FAILED");
        body.put("jsonRpcErrorCode", e.errorCode());
        body.put("message", e.errorMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    /** 官方 SDK 侧的 JSON-RPC 错误。 */
    @ExceptionHandler(McpError.class)
    public ResponseEntity<Map<String, Object>> handleSdkError(McpError e) {
        log.warn("官方 SDK MCP 调用失败：{}", e.getMessage());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "MCP_CALL_FAILED");
        body.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleBadRequest(IllegalArgumentException e) {
        return Map.of("error", "INVALID_REQUEST", "message", e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException e) {
        log.error("请求处理失败", e);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", e.getClass().getSimpleName());
        body.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
