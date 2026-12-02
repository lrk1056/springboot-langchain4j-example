package com.lrk.dto;

import java.util.Map;

/**
 * Controller 返回给浏览器的视图对象，三种传输共用同一套结构，便于直接对比结果。
 */
public final class McpInvokeViews {

    private McpInvokeViews() {
    }

    public record ToolInfo(String name, String description, Map<String, Object> parameters) {
    }

    public record ToolCallResult(String tool, boolean error, String result) {
    }
}
