package com.travel.agent.agent;

import com.travel.agent.dto.BudgetValidationResult;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface BudgetValidationAgent {

    @UserMessage("""
            请校验以下旅行方案的预算：

            用户总预算：{{budget}}元
            旅游天数：{{duration}}天

            费用明细：
            交通费用：{{transportCost}}元
            住宿费用：{{accommodationCost}}元
            活动费用：{{activityCost}}元

            请进行详细的预算分析和校验。
            """)
    BudgetValidationResult validate(
            @V("budget") double budget,
            @V("duration") int duration,
            @V("transportCost") double transportCost,
            @V("accommodationCost") double accommodationCost,
            @V("activityCost") double activityCost
    );
}
