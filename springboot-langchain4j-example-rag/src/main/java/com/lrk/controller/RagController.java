package com.lrk.controller;

import com.lrk.service.RagService;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
public class RagController {

    @Resource
    private OpenAiEmbeddingModel embeddingModel;
    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;
    @Resource
    private RagService ragService;

    @RequestMapping("/addDocs")
    public String addDocs() {
        try {
            // 1. 读取 upload 下所有文件（txt / md 等）
            List<Document> documents = ClassPathDocumentLoader.loadDocuments("docs", new ApacheTikaDocumentParser());

            // 2. 构建入库管道：切分 -> 向量化 -> 写入 Redis
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingStore(embeddingStore) // 向量存储
                    .embeddingModel(embeddingModel) // 向量模型
                    // 小文档可 300~500 字符一段，重叠 50 提升检索效果
                    .documentSplitter(DocumentSplitters.recursive(400, 50)) // 切分
                    .build();

            ingestor.ingest(documents); // 入库
            return "OK，已入库 " + documents.size() + " 个文件";
        } catch (Exception e) {
            e.printStackTrace();
            return "入库失败: " + e.getMessage();
        }
    }

    @RequestMapping(value = "/search", produces = "text/html;charset=utf-8")
    public Flux<String> search() {
        String question = "Spring AI 函数调用是啥？";    // md 内容
//        String question = "向量模型的维度切块大小对检索有啥影响？";    // pdf 内容
        return ragService.chat(question);
    }

}
