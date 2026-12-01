package com.lrk.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 天气查询工具：既可以被本地 AiService 直接调用，也可以通过 MCP 暴露给远程客户端。
 */
@Component
public class WeatherTool {

    private static final Map<String, String> WEATHER = new LinkedHashMap<>();

    static {
        WEATHER.put("北京", "温度25℃、天气晴转多云、湿度70%、风力3级");
        WEATHER.put("上海", "温度28℃、天气晴转小雨、湿度60%、风力4级");
        WEATHER.put("成都", "温度23℃、天气小雨、湿度65%、风力3级");
        WEATHER.put("广州", "温度31℃、天气多云、湿度75%、风力2级");
        WEATHER.put("深圳", "温度30℃、天气雷阵雨、湿度80%、风力3级");
        WEATHER.put("杭州", "温度27℃、天气晴、湿度58%、风力2级");
    }

    @Tool("根据城市名称查询当前天气，返回温度、天气现象、湿度、风力等")
    public String getWeather(@P("中国城市名称，如：北京、上海、成都") String city) {
        String normalized = city == null ? "" : city.trim();
        String weather = WEATHER.get(normalized);
        if (weather == null) {
            return "暂不支持该城市查询天气：" + normalized + "。当前支持：" + String.join("、", WEATHER.keySet());
        }
        return normalized + "天气：" + weather;
    }
}
