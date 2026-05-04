package com.travel.agent.agent.impl;

import com.travel.agent.agent.TravelPlanAgent;
import com.travel.agent.dto.TravelPlanStrategy;
import com.travel.agent.service.PromptService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.web.search.WebSearchTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TravelPlanAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;

    @Autowired(required = false)
    private WebSearchTool webSearchTool;

    public TravelPlanAgentImpl(ChatLanguageModel chatModel, PromptService promptService) {
        this.chatModel = chatModel;
        this.promptService = promptService;
    }

    public TravelPlanAgent create() {
        var builder = AiServices.builder(TravelPlanAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId ->
                        promptService.getSystemPrompt("travel-plan"));

        if (webSearchTool != null) {
            log.info("TravelPlanAgent: WebSearchTool已注册");
            builder.tools(webSearchTool);
        }

        TravelPlanAgent agent = builder.build();
        return new LoggingTravelPlanAgent(agent);
    }

    private static class LoggingTravelPlanAgent implements TravelPlanAgent {
        private final TravelPlanAgent delegate;

        LoggingTravelPlanAgent(TravelPlanAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public TravelPlanStrategy plan(String departure, String destination, double budget, int duration, String travelDate, String analysisReport) {
            log.info("【TravelPlanAgent】输入: departure={}, destination={}, budget={}, duration={}, travelDate={}",
                    departure, destination, budget, duration, travelDate);
            long startTime = System.currentTimeMillis();
            try {
                TravelPlanStrategy result = delegate.plan(departure, destination, budget, duration, travelDate, analysisReport);
                log.info("【TravelPlanAgent】输出: itineraryOverview={}, transportationPreference={}, hotelPreference={}, duration={}ms",
                        result.getItineraryOverview(), result.getTransportationPreference(), result.getHotelPreference(), System.currentTimeMillis() - startTime);
                log.info("【TravelPlanAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【TravelPlanAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
