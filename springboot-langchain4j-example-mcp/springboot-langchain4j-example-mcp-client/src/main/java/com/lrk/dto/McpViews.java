package com.lrk.dto;

import java.util.List;
import java.util.Map;

/**
 * 客户端 controller 返回给浏览器的视图对象，便于直接观察 MCP 协议结果。
 */
public final class McpViews {

    private McpViews() {
    }

    public record ToolInfo(String name, String description, Map<String, Object> parameters) {
    }

    public record ToolCallResult(String tool, boolean error, String result) {
    }

    public record ResourceInfo(String uri, String name, String description, String mimeType) {
    }

    public record ResourceContent(String uri, String mimeType, String text) {
    }

    public record PromptArgument(String name, String description, boolean required) {
    }

    public record PromptInfo(String name, String description, List<PromptArgument> arguments) {
    }

    public record PromptMessage(String role, String text) {
    }

    public record PromptResult(String name, String description, List<PromptMessage> messages) {
    }

    public record ServerStatus(String url, String status) {
    }
}
