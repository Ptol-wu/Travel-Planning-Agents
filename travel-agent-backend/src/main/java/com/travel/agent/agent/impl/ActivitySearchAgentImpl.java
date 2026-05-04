package com.travel.agent.agent.impl;

import com.travel.agent.agent.ActivitySearchAgent;
import com.travel.agent.service.PromptService;
import com.travel.agent.tool.ActivityTools;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ActivitySearchAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;
    private final ActivityTools activityTools;

    public ActivitySearchAgentImpl(ChatLanguageModel chatModel, PromptService promptService, ActivityTools activityTools) {
        this.chatModel = chatModel;
        this.promptService = promptService;
        this.activityTools = activityTools;
    }

    public ActivitySearchAgent create() {
        log.info("ActivitySearchAgent: 使用自定义批量搜索工具（每次规划最多2次搜索）");

        ActivitySearchAgent agent = AiServices.builder(ActivitySearchAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId ->
                        promptService.getSystemPrompt("activity-search"))
                .tools(activityTools)
                .build();

        return new LoggingActivitySearchAgent(agent);
    }

    private static class LoggingActivitySearchAgent implements ActivitySearchAgent {
        private final ActivitySearchAgent delegate;

        LoggingActivitySearchAgent(ActivitySearchAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public String search(String destination, int duration, String preference, double dailyBudget, String strategyContext) {
            log.info("【ActivitySearchAgent】输入: destination={}, duration={}, preference={}, dailyBudget={}",
                    destination, duration, preference, dailyBudget);
            long startTime = System.currentTimeMillis();
            try {
                String result = delegate.search(destination, duration, preference, dailyBudget, strategyContext);
                log.info("【ActivitySearchAgent】输出: resultLength={}, duration={}ms",
                        result != null ? result.length() : 0, System.currentTimeMillis() - startTime);
                log.info("【ActivitySearchAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【ActivitySearchAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
