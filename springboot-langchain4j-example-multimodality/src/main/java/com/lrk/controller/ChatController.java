package com.lrk.controller;

import com.lrk.service.VisionAssistantService;
import dev.langchain4j.data.message.ImageContent;
import jakarta.annotation.Resource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@RestController
public class ChatController {

    @Resource
    private VisionAssistantService visionAssistantService;

    @GetMapping("/image")
    public String analyzeApple() throws Exception {
        Path imagePath = new ClassPathResource("docs/img.png").getFile().toPath();
        byte[] bytes = Files.readAllBytes(imagePath);
        String base64 = Base64.getEncoder().encodeToString(bytes);
        ImageContent image = ImageContent.from(base64, "image/png");
        return visionAssistantService.analyze("请描述这张图片中的内容", image);
    }
}