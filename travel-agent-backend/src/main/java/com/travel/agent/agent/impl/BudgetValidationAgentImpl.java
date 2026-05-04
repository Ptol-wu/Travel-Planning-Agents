package com.travel.agent.agent.impl;

import com.travel.agent.agent.BudgetValidationAgent;
import com.travel.agent.dto.BudgetValidationResult;
import com.travel.agent.service.PromptService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BudgetValidationAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;

    public BudgetValidationAgentImpl(ChatLanguageModel chatModel, PromptService promptService) {
        this.chatModel = chatModel;
        this.promptService = promptService;
    }

    public BudgetValidationAgent create() {
        BudgetValidationAgent agent = AiServices.builder(BudgetValidationAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId -> 
                        promptService.getSystemPrompt("budget-validation"))
                .build();
        return new LoggingBudgetValidationAgent(agent);
    }

    private static class LoggingBudgetValidationAgent implements BudgetValidationAgent {
        private final BudgetValidationAgent delegate;

        LoggingBudgetValidationAgent(BudgetValidationAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public BudgetValidationResult validate(double budget, int duration, double transportCost, double accommodationCost, double activityCost) {
            double totalCost = transportCost + accommodationCost + activityCost;
            log.info("【BudgetValidationAgent】输入: budget={}, duration={}, transportCost={}, accommodationCost={}, activityCost={}, totalCost={}",
                    budget, duration, transportCost, accommodationCost, activityCost, totalCost);
            long startTime = System.currentTimeMillis();
            try {
                BudgetValidationResult result = delegate.validate(budget, duration, transportCost, accommodationCost, activityCost);
                log.info("【BudgetValidationAgent】输出: passed={}, totalCost={}, overBudgetPercentage={}%, duration={}ms",
                        result.isPassed(), result.getTotalCost(), result.getOverBudgetPercentage(), System.currentTimeMillis() - startTime);
                log.info("【BudgetValidationAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【BudgetValidationAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
