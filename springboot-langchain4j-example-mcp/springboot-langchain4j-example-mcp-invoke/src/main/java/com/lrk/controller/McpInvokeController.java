package com.lrk.controller;

import com.lrk.dto.McpInvokeViews.ToolCallResult;
import com.lrk.dto.McpInvokeViews.ToolInfo;
import com.lrk.service.AiChatService;
import com.lrk.service.McpGateway;
import dev.langchain4j.service.TokenStream;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 外部 MCP 服务调用入口。三种传输共用同一套路径，只有 {transport} 不同：
 * <p>
 * ModelScope 托管的地址需要先在「我的 MCP」部署该服务后生成，形如：
 *      streamable: https://mcp.api-inference.modelscope.net/{部署ID}/mcp
 *      sse       : https://mcp.api-inference.modelscope.net/{部署ID}/sse
 *
 * https://modelscope.cn/mcp/servers/A15570082312/12306/tools
 *
 * <pre>
 * GET  /mcpInvoke/{transport}/tools                工具清单
 * POST /mcpInvoke/{transport}/tools/{toolName}     调用工具，body 为参数 JSON
 * GET  /mcpInvoke/{transport}/chat?message=...     AiService 流式问答（SseEmitter）
 * GET  /mcpInvoke/{transport}/chat/flux?message=... 同一份 TokenStream，Flux 返回
 * </pre>
 * <p>
 * {transport} 取值：streamable-http（或 streamable）、sse、stdio。
 */
@RestController
@RequestMapping("/mcpInvoke")
public class McpInvokeController {

    private final Map<String, McpGateway> gateways = new LinkedHashMap<>();

    @Resource
    private AiChatService aiChatService;

    public McpInvokeController(List<McpGateway> gatewayList) {
        for (McpGateway gateway : gatewayList) {
            gateways.put(gateway.transport(), gateway);
        }
    }

    @GetMapping("/{transport}/tools")
    public List<ToolInfo> listTools(@PathVariable String transport) {
        return gateway(transport).listTools();
    }

    @PostMapping("/{transport}/tools/{toolName}")
    public ToolCallResult callTool(@PathVariable String transport,
                                   @PathVariable String toolName,
                                   @RequestBody(required = false) Map<String, Object> arguments) {
        return gateway(transport).callTool(toolName, arguments);
    }

    /**
     * See 流式问答，返回 text/event-stream，每个 token 一条 data。第三个工具调用链路（模型 → 工具 → 模型）全部走 {transport} 指定的 MCP 客户端。
     */
    @GetMapping(value = "/{transport}/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8")
    public SseEmitter chat(@PathVariable String transport, @RequestParam("message") String message,
                           HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        SseEmitter emitter = new SseEmitter(180_000L);
        TokenStream stream = aiChatService.chat(transport, message);
        stream.onPartialResponse(token -> {
                    try {
                        emitter.send(token);
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                })
                .onCompleteResponse(r -> emitter.complete())
                .onError(emitter::completeWithError)
                .start();
        return emitter;
    }

    /**
     * Flux 流式回答
     */
    @GetMapping(value = "/{transport}/chat/flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8")
//    @GetMapping(value = "/{transport}/chat/flux", produces = "text/html;charset=utf-8")
    public Flux<String> chatFlux(@PathVariable String transport, @RequestParam("message") String message,
                                 HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        return aiChatService.chatFlux(transport, message);
    }

    private McpGateway gateway(String transport) {
        McpGateway gateway = gateways.get(transport);
        if (gateway != null) {
            return gateway;
        }
        // 允许 /streamable 这样的简写
        if ("streamable".equalsIgnoreCase(transport)) {
            return gateways.get("streamable-http");
        }
        throw new IllegalArgumentException("不支持的传输方式：" + transport + "，可选：" + gateways.keySet());
    }
}
