package com.travel.agent.agent;

import com.travel.agent.agent.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AgentFactory {

    private final DestinationAnalysisAgentImpl destinationAnalysisImpl;
    private final TravelPlanAgentImpl travelPlanImpl;
    private final BudgetValidationAgentImpl budgetValidationImpl;
    private final TransportSearchAgentImpl transportSearchImpl;
    private final HotelSearchAgentImpl hotelSearchImpl;
    private final ActivitySearchAgentImpl activitySearchImpl;

    public AgentFactory(DestinationAnalysisAgentImpl destinationAnalysisImpl,
                        TravelPlanAgentImpl travelPlanImpl,
                        BudgetValidationAgentImpl budgetValidationImpl,
                        TransportSearchAgentImpl transportSearchImpl,
                        HotelSearchAgentImpl hotelSearchImpl,
                        ActivitySearchAgentImpl activitySearchImpl) {
        this.destinationAnalysisImpl = destinationAnalysisImpl;
        this.travelPlanImpl = travelPlanImpl;
        this.budgetValidationImpl = budgetValidationImpl;
        this.transportSearchImpl = transportSearchImpl;
        this.hotelSearchImpl = hotelSearchImpl;
        this.activitySearchImpl = activitySearchImpl;

        log.info("Agent工厂初始化完成");
    }

    public DestinationAnalysisAgent getDestinationAnalysisAgent() {
        return destinationAnalysisImpl.create();
    }

    public TravelPlanAgent getTravelPlanAgent() {
        return travelPlanImpl.create();
    }

    public BudgetValidationAgent getBudgetValidationAgent() {
        return budgetValidationImpl.create();
    }

    public TransportSearchAgent getTransportSearchAgent() {
        return transportSearchImpl.create();
    }

    public HotelSearchAgent getHotelSearchAgent() {
        return hotelSearchImpl.create();
    }

    public ActivitySearchAgent getActivitySearchAgent() {
        return activitySearchImpl.create();
    }
}
