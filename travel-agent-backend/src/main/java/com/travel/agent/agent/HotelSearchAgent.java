package com.travel.agent.agent;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface HotelSearchAgent {

    @UserMessage("""
            请搜索{{destination}}的住宿：

            入住日期：{{checkInDate}}
            退房日期：{{checkOutDate}}
            客人数量：{{guestCount}}人
            偏好：{{preference}}
            每晚预算上限：{{budgetPerNight}}元

            【旅行策略参考】
            {{strategyContext}}
            【/旅行策略参考】

            请使用网络搜索工具获取最新的实时酒店信息，
            然后根据搜索结果推荐1-2个最优住宿方案。
            """)
    String search(
            @V("destination") String destination,
            @V("checkInDate") String checkInDate,
            @V("checkOutDate") String checkOutDate,
            @V("guestCount") int guestCount,
            @V("preference") String preference,
            @V("budgetPerNight") double budgetPerNight,
            @V("strategyContext") String strategyContext
    );
}
