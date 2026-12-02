package com.lrk.service;

import com.lrk.dto.Mcp2Views.PromptInfo;
import com.lrk.dto.Mcp2Views.ResourceInfo;
import com.lrk.dto.Mcp2Views.ServerStatus;
import com.lrk.dto.Mcp2Views.ToolCallResult;
import com.lrk.dto.Mcp2Views.ToolInfo;

import java.util.List;
import java.util.Map;

/**
 * 两种传输的统一门面：Controller 只依赖这个接口，不关心底层是哪种客户端。
 */
public interface McpGateway {

    /** 传输标识，用作 URL 路径，例如 streamable-http、sse。 */
    String transport();

    /** 该传输对应的端点地址，用于展示与报错提示。 */
    String url();

    List<ToolInfo> listTools();

    ToolCallResult callTool(String toolName, Map<String, Object> arguments);

    List<ResourceInfo> listResources();

    List<PromptInfo> listPrompts();

    ServerStatus health();
}
