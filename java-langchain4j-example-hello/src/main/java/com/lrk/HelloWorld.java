package com.lrk;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class HelloWorld {

    private static void demo1() {
        // 创建模型
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("AI_DASHSCOPE_API_KEY")) // 获取环境变量 OPENAI_API_KEY 密钥
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1") // 设置模型地址
                .modelName("qwen3.6-plus") // 设置模型名称
                .logRequests(true) // 打印请求信息
                .logResponses(true) // 打印响应信息
                .build(); // 构建模型
        // 调用模型
        String answer = model.chat("你是谁?");
        System.out.println(answer);
    }

    private static void demo2() {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("http://localhost:11434/v1")
                .modelName("qwen3:4b")
                .logRequests(true)
                .logResponses(true)
                .build();
        String answer = model.chat("你是谁?");
        System.out.println(answer);
    }


    public static void main(String[] args) {
        demo1();
    }

}
