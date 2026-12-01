package com.lrk.controller;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StoreEmController {

    @Resource
    private OpenAiEmbeddingModel embeddingModel;
    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;


    @RequestMapping("/addDoc")
    public String addDoc() {
        // 清空旧数据，避免重复调用产生重复文档
        embeddingStore.removeAll();

        List<String> docs = List.of("我喜欢吃苹果", "我喜欢吃香蕉", "今天天气真好");
        for (String text : docs) {
            TextSegment segment = TextSegment.from(text); // 创建文本片段
            Embedding embedding = embeddingModel.embed(segment).content(); // 创建嵌入向量
            String emId = embeddingStore.add(embedding, segment);// 添加文档
            System.out.println("Added document with ID: " + emId);
        }
        return "OK";
    }

    @RequestMapping("/query")
    public String query() {
        Embedding queryEmbedding = embeddingModel.embed("我喜欢什么水果 ?").content(); // 创建查询向量
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding) // 设置查询向量
                .maxResults(2) // 最多返回2个结果
                .build();
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(request).matches();
        for (EmbeddingMatch<TextSegment> match : matches) {
            System.out.println(match.embedded().text());
        }
        return "OK";
    }
}
