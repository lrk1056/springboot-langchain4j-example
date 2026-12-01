package com.lrk.controller;


import com.lrk.model.TopicBooks;
import com.lrk.service.BookAssistantService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/book")
public class MyBookChatController {

    @Resource
    private BookAssistantService bookAssistantService;

    @RequestMapping(value = "/recommend")
    public TopicBooks recommend() {
        return bookAssistantService.recommendBooks("java");
    }

}
