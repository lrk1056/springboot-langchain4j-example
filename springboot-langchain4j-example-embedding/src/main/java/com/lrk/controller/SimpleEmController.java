package com.lrk.controller;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
public class SimpleEmController {

    @Resource
    private OpenAiEmbeddingModel embeddingModel;

    /**
     * 示例 1： 嵌入文本示例
     */
    @RequestMapping("/em")
    public String em() {
        Response<Embedding> response = embeddingModel.embed("HelloWorld");
        float[] vector = response.content().vector(); // 浮点数组
        int dim = response.content().dimension(); // 维度

        System.out.println("vector:" + vector.length);
        System.out.println("dim:" + dim);
        System.out.println(Arrays.toString(vector));
        return "OK";
    }

    /**
     * 示例 2： 计算向量的欧式距离示例，距离越小越相似
     */
    @RequestMapping("/em2")
    public String em2() {
        float[] textVector1 = embeddingModel.embed("我喜欢吃苹果").content().vector();
        float[] textVector2 = embeddingModel.embed("我喜欢吃香蕉").content().vector();
        float[] textVector3 = embeddingModel.embed("今天天气真好").content().vector();
        double dist12 = euclideanDistance(textVector1, textVector2);
        double dist13 = euclideanDistance(textVector1, textVector3);
        System.out.println("textVector1 与 textVector2 欧氏距离: " + dist12);
        System.out.println("textVector1 与 textVector3 欧氏距离: " + dist13);
        return "OK";
    }

    /**
     * 计算两个向量的欧式距离
     */
    public static double euclideanDistance(float[] a, float[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("向量维度不一致");
        }
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - b[i];
            sum += d * d;
        }
        return Math.sqrt(sum);
    }

}
