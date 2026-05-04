package com.travel.agent.config;

import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchTool;
import dev.langchain4j.web.search.searchapi.SearchApiWebSearchEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
public class WebSearchConfig {

    @Value("${searchapi.api-key:}")
    private String apiKey;

    @Value("${searchapi.engine:baidu}")
    private String engine;

    @Value("${searchapi.timeout:30}")
    private int timeoutSeconds;

    @Value("${searchapi.gl:cn}")
    private String gl;

    @Value("${searchapi.hl:zh-cn}")
    private String hl;

    @Bean
    @ConditionalOnExpression("!'${searchapi.api-key:}'.isEmpty()")
    public WebSearchEngine webSearchEngine() {
        log.info("初始化WebSearchEngine: engine={}, timeout={}s, gl={}, hl={}",
                engine, timeoutSeconds, gl, hl);

        Map<String, Object> optionalParameters = new HashMap<>();
        optionalParameters.put("gl", gl);
        optionalParameters.put("hl", hl);

        return SearchApiWebSearchEngine.builder()
                .apiKey(apiKey)
                .engine(engine)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .optionalParameters(optionalParameters)
                .build();
    }

    @Bean
    @ConditionalOnExpression("!'${searchapi.api-key:}'.isEmpty()")
    public WebSearchTool webSearchTool(WebSearchEngine webSearchEngine) {
        log.info("初始化WebSearchTool");
        return WebSearchTool.from(webSearchEngine);
    }
}
