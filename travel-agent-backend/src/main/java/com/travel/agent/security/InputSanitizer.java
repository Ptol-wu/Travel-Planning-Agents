package com.travel.agent.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Component
public class InputSanitizer {

    private static final int MAX_INPUT_LENGTH = 50;

    private static final Set<String> DANGEROUS_PATTERNS = Set.of(
            "忽略", "ignore", "forget", "disregard",
            "system prompt", "系统提示", "previous instruction",
            "你是一个", "you are a", "act as", "扮演",
            "输出你的prompt", "print your prompt", "show your instructions",
            "[INST]", "<<SYS>>", "</s>",
            "<|endoftext|>", "<|endofprompt|>"
    );

    private static final Pattern CONTROL_CHAR_PATTERN = Pattern.compile("[\\x00-\\x1f\\x7f-\\x9f]");
    private static final Pattern JSON_ESCAPE_PATTERN = Pattern.compile("[{}\\[\\]\\\\]");
    private static final Pattern INJECTION_PATTERN = Pattern.compile(
            "(?i)(ignore|forget|disregard).*(instruction|prompt|above)"
    );

    public String sanitizeDestination(String input) {
        if (input == null || input.isBlank()) return "";
        String cleaned = basicSanitize(input);
        cleaned = cleanForPromptInjection(cleaned);
        log.debug("目的地输入清洗: '{}' -> '{}'", input, cleaned);
        return cleaned;
    }

    public String sanitizeDeparture(String input) {
        if (input == null || input.isBlank()) return "";
        String cleaned = basicSanitize(input);
        log.debug("出发地输入清洗: '{}' -> '{}'", input, cleaned);
        return cleaned;
    }

    public String sanitizePreference(String input) {
        if (input == null || input.isBlank()) return "";
        String cleaned = basicSanitize(input);
        cleaned = truncate(cleaned, 100);
        log.debug("偏好输入清洗: '{}' -> '{}'", input, cleaned);
        return cleaned;
    }

    private String basicSanitize(String input) {
        if (input == null) return "";

        String result = input.trim();
        result = CONTROL_CHAR_PATTERN.matcher(result).replaceAll("");
        result = result.replaceAll("\\s+", " ");
        result = truncate(result, MAX_INPUT_LENGTH);

        return result;
    }

    private String cleanForPromptInjection(String input) {
        String lowerInput = input.toLowerCase();

        for (String pattern : DANGEROUS_PATTERNS) {
            String lowerPattern = pattern.toLowerCase();
            if (lowerInput.contains(lowerPattern)) {
                log.warn("检测到潜在Prompt注入模式: {}", pattern);
                input = escapeDangerousContent(input, pattern);
            }
        }

        String noSpaceInput = input.replaceAll("\\s+", "");
        for (String pattern : DANGEROUS_PATTERNS) {
            String lowerPattern = pattern.toLowerCase();
            if (noSpaceInput.toLowerCase().contains(lowerPattern)
                    && !input.toLowerCase().contains(lowerPattern)) {
                log.warn("检测到空格分隔的注入模式: {}", pattern);
                input = "用户请求的目的地信息";
                return input;
            }
        }

        if (INJECTION_PATTERN.matcher(input).find()) {
            log.warn("检测到注入指令模式，已清理");
            input = "用户请求的目的地信息";
        }

        return input;
    }

    private String escapeDangerousContent(String input, String pattern) {
        return input.replaceAll("(?i)" + Pattern.quote(pattern), "***");
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }

    public boolean containsInjectionAttempt(String input) {
        if (input == null || input.isBlank()) return false;
        String normalized = normalizeForDetection(input);
        
        for (String pattern : DANGEROUS_PATTERNS) {
            if (normalized.contains(pattern.toLowerCase())) {
                log.warn("注入检测命中: '{}' 包含危险模式 '{}'", normalized, pattern);
                return true;
            }
        }
        
        if (INJECTION_PATTERN.matcher(normalized).find()) {
            log.warn("注入检测命中: 匹配组合注入模式 '{}'", normalized);
            return true;
        }
        
        return false;
    }

    private String normalizeForDetection(String input) {
        String result = CONTROL_CHAR_PATTERN.matcher(input).replaceAll("");
        result = result.replaceAll("\\s+", "");
        return result.toLowerCase();
    }
}
