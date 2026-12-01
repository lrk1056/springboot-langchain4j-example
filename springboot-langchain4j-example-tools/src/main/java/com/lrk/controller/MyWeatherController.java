package com.lrk.controller;


import com.lrk.service.WeatherAssistantService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weather")
public class MyWeatherController {

    @Resource
    private WeatherAssistantService weatherAssistantService;

    @RequestMapping("/chat")
    public String chat() {
        return weatherAssistantService.chat("北京今天天气怎恶意");
    }

}
