package com.lrk.dto;

import java.util.List;
import java.util.Map;

/**
 * Controller 返回给浏览器的视图对象，两种传输共用同一套结构，便于直接对比结果。
 */
public final class Mcp2Views {

    private Mcp2Views() {
    }

    public record TransportInfo(String transport, String url) {
    }

    public record ServerInfo(String serverName, String protocolVersion, List<TransportInfo> transports) {
    }

    public record ToolInfo(String name, String description, Map<String, Object> parameters) {
    }

    public record ToolCallResult(String tool, boolean error, String result) {
    }

    public record ResourceInfo(String uri, String name, String description, String mimeType) {
    }

    public record PromptArgument(String name, String description, Boolean required) {
    }

    public record PromptInfo(String name, String description, List<PromptArgument> arguments) {
    }

    public record ServerStatus(String transport, String url, String status) {
    }
}
