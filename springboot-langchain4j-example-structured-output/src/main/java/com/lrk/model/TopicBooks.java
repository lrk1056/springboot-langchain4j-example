package com.lrk.model;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("按主题推荐的书籍列表")
public record TopicBooks(
        @Description("用户指定的书籍主题，例如：Java 并发、Spring Boot") String topic,
        @Description("推荐书目列表，每项格式：书名 - 作者，推荐 3~5 本") List<String> books
) {
}