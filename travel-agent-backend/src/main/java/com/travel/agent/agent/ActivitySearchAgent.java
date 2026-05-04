package com.travel.agent.agent;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ActivitySearchAgent {

    @UserMessage("""
            请为{{destination}}的{{duration}}天旅行搜索活动：

            偏好：{{preference}}
            每日预算：{{dailyBudget}}元

            【旅行策略参考】
            {{strategyContext}}
            【/旅行策略参考】

            请使用网络搜索工具获取最新的实时景点和活动信息，
            然后根据搜索结果制定详细的每日活动安排。
            """)
    String search(
            @V("destination") String destination,
            @V("duration") int duration,
            @V("preference") String preference,
            @V("dailyBudget") double dailyBudget,
            @V("strategyContext") String strategyContext
    );
}
