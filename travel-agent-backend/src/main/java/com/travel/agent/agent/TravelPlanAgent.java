package com.travel.agent.agent;

import com.travel.agent.dto.TravelPlanStrategy;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TravelPlanAgent {

    @UserMessage("""
            请为以下旅行需求制定规划策略：

            出发地：{{departure}}
            目的地：{{destination}}
            总预算：{{budget}}元
            旅游天数：{{duration}}天
            出行日期：{{travelDate}}

            目的地分析报告：
            {{analysis_report}}

            请根据以上信息制定详细的旅行策略。
            """)
    TravelPlanStrategy plan(
            @V("departure") String departure,
            @V("destination") String destination,
            @V("budget") double budget,
            @V("duration") int duration,
            @V("travelDate") String travelDate,
            @V("analysis_report") String analysisReport
    );
}
