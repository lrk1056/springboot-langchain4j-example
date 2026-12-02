package com.lrk.tools;

import com.lrk.dto.McpInvokeViews.ToolCallResult;
import com.lrk.service.McpGateway;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

import java.util.Map;

/**
 * 给模型用的工具薄封装，内部转给当前选中的传输方式，因此同一套提示词
 * 可以在 streamable、sse、stdio 三条链路上复用。
 *
 * <p>只包了查票需要的三个工具，参数名与 12306-mcp 的 schema 保持一致。</p>
 */
public class RailwayTools {

    private final McpGateway gateway;

    public RailwayTools(McpGateway gateway) {
        this.gateway = gateway;
    }

    @Tool("获取今天的日期，返回 yyyy-MM-dd 格式，用于把“今天”“明天”换算成具体日期")
    public String currentDate() {
        return call("get-current-date", Map.of());
    }

    @Tool("查询车站电报码。多个车站用竖线分隔，例如 北京|郑州、北京南|上海虹桥")
    public String stationCodes(@P("stationNames") String stationNames) {
        return call("get-station-code-by-names", Map.of("stationNames", stationNames));
    }

    @Tool("查询火车票。date 为 yyyy-MM-dd；trainFilterFlags 传 G 表示只看高铁和城际")
    public String tickets(@P("date") String date,
                          @P("fromStation") String fromStation,
                          @P("toStation") String toStation,
                          @P("trainFilterFlags") String trainFilterFlags) {
        return call("get-tickets", Map.of(
                "date", date,
                "fromStation", fromStation,
                "toStation", toStation,
                "trainFilterFlags", trainFilterFlags));
    }

    private String call(String tool, Map<String, Object> arguments) {
        ToolCallResult result = gateway.callTool(tool, arguments);
        return result.error() ? "调用失败：" + result.result() : result.result();
    }
}
