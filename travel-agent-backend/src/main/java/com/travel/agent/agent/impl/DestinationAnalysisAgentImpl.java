package com.travel.agent.agent.impl;

import com.travel.agent.agent.DestinationAnalysisAgent;
import com.travel.agent.dto.DestinationAnalysisReport;
import com.travel.agent.service.PromptService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.web.search.WebSearchTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DestinationAnalysisAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;

    @Autowired(required = false)
    private WebSearchTool webSearchTool;

    public DestinationAnalysisAgentImpl(ChatLanguageModel chatModel, PromptService promptService) {
        this.chatModel = chatModel;
        this.promptService = promptService;
    }

    public DestinationAnalysisAgent create() {
        var builder = AiServices.builder(DestinationAnalysisAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId ->
                        promptService.getSystemPrompt("destination-analysis"));

        if (webSearchTool != null) {
            log.info("DestinationAnalysisAgent: WebSearchTool已注册");
            builder.tools(webSearchTool);
        }

        DestinationAnalysisAgent agent = builder.build();
        return new LoggingDestinationAnalysisAgent(agent);
    }

    private static class LoggingDestinationAnalysisAgent implements DestinationAnalysisAgent {
        private final DestinationAnalysisAgent delegate;

        LoggingDestinationAnalysisAgent(DestinationAnalysisAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public DestinationAnalysisReport analyze(String destination, String travelDate, int duration, String ragContext) {
            log.info("【DestinationAnalysisAgent】输入: destination={}, travelDate={}, duration={}", destination, travelDate, duration);
            long startTime = System.currentTimeMillis();
            try {
                DestinationAnalysisReport result = delegate.analyze(destination, travelDate, duration, ragContext);
                log.info("【DestinationAnalysisAgent】输出: destinationName={}, bestTravelSeason={}, averageDailyBudget={}, duration={}ms",
                        result.getDestinationName(), result.getBestTravelSeason(), result.getAverageDailyBudget(), System.currentTimeMillis() - startTime);
                log.info("【DestinationAnalysisAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【DestinationAnalysisAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
