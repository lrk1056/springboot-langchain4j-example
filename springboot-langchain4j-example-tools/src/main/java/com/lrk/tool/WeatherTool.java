package com.lrk.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class WeatherTool {

    @Tool("根据城市名称查询当前天气，返回温度、天气现象、湿度、风力等")
    public String getWeather(@P("中国城市名称，如：北京、上海、成都") String city) {
        // 模拟逻辑
        if ("北京".equals(city)) {
            return "北京天气：温度25℃、天气晴转多云、湿度70%、风力3级";
        } else if ("上海".equals(city)) {
            return "上海天气：温度28℃、天气晴转小雨、湿度60%、风力4级";
        } else if ("成都".equals(city)) {
            return "成都天气：温度23℃、天气晴转小雨、湿度65%、风力3级";
        }
        return "暂不支持该城市查询天气";
    }
}