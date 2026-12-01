package com.lrk.controller;


import com.lrk.service.TravelAssistantService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/travel")
public class MyTravelChatController {

    @Resource
    private TravelAssistantService travelAssistantService;

    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(String question) {
        return travelAssistantService.chat("开封有哪些好玩的地方");
    }

    @RequestMapping(value = "/analyze", produces = "text/html;charset=utf-8")
    public Flux<String> analyze() {
        return travelAssistantService.analyzeSentiment("黄山真是太美了");
    }

    @RequestMapping(value = "/plan", produces = "text/html;charset=utf-8")
    public Flux<String> plan() {
        return travelAssistantService.planTrip("成都", 2, "美食和熊猫");
    }

}
