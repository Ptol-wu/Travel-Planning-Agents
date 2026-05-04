package com.travel.agent.agent;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TransportSearchAgent {

    @UserMessage("""
            请搜索从{{departure}}到{{destination}}的交通选项：

            出发日期：{{travelDate}}
            偏好：{{preference}}

            【旅行策略参考】
            {{strategyContext}}
            【/旅行策略参考】

            请使用网络搜索工具获取最新的实时交通信息（包括航班、高铁、火车等），
            然后根据搜索结果推荐2-3个最优交通方案。
            """)
    String search(
            @V("departure") String departure,
            @V("destination") String destination,
            @V("travelDate") String travelDate,
            @V("preference") String preference,
            @V("strategyContext") String strategyContext
    );
}
