package com.travel.agent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DocumentLoader {

    private static final String KNOWLEDGE_BASE_PATTERN = "classpath:knowledge-base/*.md";

    public List<String> loadKnowledgeBase() {
        List<String> documents = new ArrayList<>();
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        try {
            Resource[] resources = resolver.getResources(KNOWLEDGE_BASE_PATTERN);
            log.info("扫描到 {} 个知识库文档", resources.length);

            for (Resource resource : resources) {
                String fileName = resource.getFilename();
                try (InputStream is = resource.getInputStream()) {
                    String content = readFromStream(is);
                    documents.add(content);
                    log.info("加载知识库文档: {}", fileName);
                } catch (IOException e) {
                    log.error("读取知识库文档失败: {}", fileName, e);
                }
            }
        } catch (IOException e) {
            log.error("扫描知识库目录失败", e);
        }

        log.info("共加载 {} 个知识库文档", documents.size());
        return documents;
    }

    private String readFromStream(InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}
