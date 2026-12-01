package com.lrk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "langchain4j.redis")
@EnableConfigurationProperties(RedisChatMemoryProp.class)
public class RedisChatMemoryProp {
    private String host;
    private int port;
    private String password;
    private long ttlSeconds;    // 过期时间，单位秒

}