package com.travel.agent.agent.impl;

import com.travel.agent.agent.TransportSearchAgent;
import com.travel.agent.service.PromptService;
import com.travel.agent.tool.TransportTools;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TransportSearchAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;
    private final TransportTools transportTools;

    public TransportSearchAgentImpl(ChatLanguageModel chatModel, PromptService promptService, TransportTools transportTools) {
        this.chatModel = chatModel;
        this.promptService = promptService;
        this.transportTools = transportTools;
    }

    public TransportSearchAgent create() {
        log.info("TransportSearchAgent: 使用自定义批量搜索工具（每次规划最多2次搜索）");

        TransportSearchAgent agent = AiServices.builder(TransportSearchAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId ->
                        promptService.getSystemPrompt("transport-search"))
                .tools(transportTools)
                .build();

        return new LoggingTransportSearchAgent(agent);
    }

    private static class LoggingTransportSearchAgent implements TransportSearchAgent {
        private final TransportSearchAgent delegate;

        LoggingTransportSearchAgent(TransportSearchAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public String search(String departure, String destination, String travelDate, String preference, String strategyContext) {
            log.info("【TransportSearchAgent】输入: departure={}, destination={}, travelDate={}, preference={}",
                    departure, destination, travelDate, preference);
            long startTime = System.currentTimeMillis();
            try {
                String result = delegate.search(departure, destination, travelDate, preference, strategyContext);
                log.info("【TransportSearchAgent】输出: resultLength={}, duration={}ms",
                        result != null ? result.length() : 0, System.currentTimeMillis() - startTime);
                log.info("【TransportSearchAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【TransportSearchAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
