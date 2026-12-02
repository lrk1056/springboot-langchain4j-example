package com.lrk.service;

import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;

import java.util.List;
import java.util.Map;

/**
 * 三种传输的统一门面，只保留两件事：列工具、调工具。
 */
public interface McpGateway {

    /** 传输标识，用作 URL 路径，例如 streamable-http、sse、stdio。 */
    String transport();

    List<ToolInfo> listTools();

    ToolCallResult callTool(String toolName, Map<String, Object> arguments);
}
