package com.travel.agent.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class PromptService {

    @Value("${travel-agent.prompts.location:classpath:prompts/}")
    private String promptsLocation;

    private final Map<String, PromptTemplate> promptCache = new ConcurrentHashMap<>();
    private final Yaml yaml = new Yaml();
    private final PathMatchingResourcePatternResolver resourceResolver = new PathMatchingResourcePatternResolver();

    @PostConstruct
    public void init() {
        log.info("开始加载Prompt配置文件...");
        loadAllPrompts();
        log.info("Prompt配置加载完成，共 {} 个模板", promptCache.size());
    }

    private void loadAllPrompts() {
        try {
            Resource[] resources = resourceResolver.getResources(promptsLocation + "*.yml");
            
            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    Map<String, Object> root = yaml.load(is);
                    if (root != null) {
                        processPromptMap(root, "");
                    }
                    log.debug("加载Prompt文件: {}", resource.getFilename());
                }
            }
        } catch (IOException e) {
            log.error("加载Prompt配置文件失败", e);
            throw new RuntimeException("Failed to load prompt configurations", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void processPromptMap(Map<String, Object> map, String prefix) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                Map<String, Object> nestedMap = (Map<String, Object>) value;
                if (nestedMap.containsKey("system") || nestedMap.containsKey("user")) {
                    PromptTemplate template = new PromptTemplate(
                            (String) nestedMap.getOrDefault("system", ""),
                            (String) nestedMap.getOrDefault("user", "")
                    );
                    promptCache.put(key, template);
                    log.debug("注册Prompt模板: {}", key);
                } else {
                    processPromptMap(nestedMap, key);
                }
            }
        }
    }

    public String getSystemPrompt(String agentKey) {
        PromptTemplate template = getTemplate(agentKey);
        return template != null ? template.system() : "";
    }

    public String getUserPrompt(String agentKey) {
        PromptTemplate template = getTemplate(agentKey);
        return template != null ? template.user() : "";
    }

    public PromptTemplate getPromptPair(String agentKey) {
        return getTemplate(agentKey);
    }

    public String renderSystemPrompt(String agentKey, Map<String, Object> variables) {
        return render(getSystemPrompt(agentKey), variables);
    }

    public String renderUserPrompt(String agentKey, Map<String, Object> variables) {
        return render(getUserPrompt(agentKey), variables);
    }

    private String render(String template, Map<String, Object> variables) {
        if (template == null || template.isBlank()) {
            return "";
        }

        String result = template;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace(placeholder, value);

            String bracePlaceholder = "{" + entry.getKey() + "}";
            result = result.replace(bracePlaceholder, value);
        }

        return result;
    }

    private PromptTemplate getTemplate(String key) {
        PromptTemplate template = promptCache.get(key);
        if (template == null) {
            log.warn("未找到Prompt模板: {}", key);
        }
        return template;
    }

    public void reload() {
        log.info("重新加载所有Prompt配置...");
        promptCache.clear();
        loadAllPrompts();
        log.info("Prompt配置重新加载完成");
    }

    public Map<String, PromptTemplate> getAllPrompts() {
        return Map.copyOf(promptCache);
    }

    public record PromptTemplate(String system, String user) {}
}
