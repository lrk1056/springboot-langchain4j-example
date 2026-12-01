package com.lrk.controller;


import com.lrk.service.WeatherAssistantService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务端本地的 AiService 示例：模型直接调用本地 @Tool，不经过 MCP。
 * MCP 的远程调用示例见客户端模块。
 */
@RestController
@RequestMapping("/weather")
public class MyWeatherController {

    @Resource
    private WeatherAssistantService weatherAssistantService;

    @RequestMapping("/chat")
    public String chat(@RequestParam(value = "message", defaultValue = "北京今天天气怎么样") String message) {
        return weatherAssistantService.chat(message);
    }

}
