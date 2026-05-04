package com.travel.agent.agent.impl;

import com.travel.agent.agent.HotelSearchAgent;
import com.travel.agent.service.PromptService;
import com.travel.agent.tool.HotelTools;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HotelSearchAgentImpl {

    private final ChatLanguageModel chatModel;
    private final PromptService promptService;
    private final HotelTools hotelTools;

    public HotelSearchAgentImpl(ChatLanguageModel chatModel, PromptService promptService, HotelTools hotelTools) {
        this.chatModel = chatModel;
        this.promptService = promptService;
        this.hotelTools = hotelTools;
    }

    public HotelSearchAgent create() {
        log.info("HotelSearchAgent: 使用自定义批量搜索工具（每次规划最多2次搜索）");

        HotelSearchAgent agent = AiServices.builder(HotelSearchAgent.class)
                .chatLanguageModel(chatModel)
                .systemMessageProvider(chatMemoryId ->
                        promptService.getSystemPrompt("hotel-search"))
                .tools(hotelTools)
                .build();

        return new LoggingHotelSearchAgent(agent);
    }

    private static class LoggingHotelSearchAgent implements HotelSearchAgent {
        private final HotelSearchAgent delegate;

        LoggingHotelSearchAgent(HotelSearchAgent delegate) {
            this.delegate = delegate;
        }

        @Override
        public String search(String destination, String checkInDate, String checkOutDate, int guestCount, String preference, double budgetPerNight, String strategyContext) {
            log.info("【HotelSearchAgent】输入: destination={}, checkInDate={}, checkOutDate={}, guestCount={}, preference={}, budgetPerNight={}",
                    destination, checkInDate, checkOutDate, guestCount, preference, budgetPerNight);
            long startTime = System.currentTimeMillis();
            try {
                String result = delegate.search(destination, checkInDate, checkOutDate, guestCount, preference, budgetPerNight, strategyContext);
                log.info("【HotelSearchAgent】输出: resultLength={}, duration={}ms",
                        result != null ? result.length() : 0, System.currentTimeMillis() - startTime);
                log.info("【HotelSearchAgent】原始输出: {}", result);
                return result;
            } catch (Exception e) {
                log.error("【HotelSearchAgent】执行失败: {}", e.getMessage(), e);
                throw e;
            }
        }
    }
}
