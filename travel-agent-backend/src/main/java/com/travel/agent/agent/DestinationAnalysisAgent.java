package com.travel.agent.agent;

import com.travel.agent.dto.DestinationAnalysisReport;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface DestinationAnalysisAgent {

    @UserMessage("""
            请分析以下目的地：

            目的地名称：{{destination}}
            计划出行日期：{{travelDate}}
            旅游天数：{{duration}}天

            {{destination_info}}
            """)
    DestinationAnalysisReport analyze(
            @V("destination") String destination,
            @V("travelDate") String travelDate,
            @V("duration") int duration,
            @V("destination_info") String ragContext
    );
}
