package com.travel.agent.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelPlanResult {

    @JsonProperty("requestId")
    private String requestId;

    @JsonProperty("destinationAnalysis")
    private DestinationAnalysisReport destinationAnalysis;

    @JsonProperty("strategy")
    private TravelPlanStrategy strategy;

    @JsonProperty("transportationOptions")
    private List<TransportationOption> transportationOptions;

    @JsonProperty("hotelOption")
    private HotelOption hotelOption;

    @JsonProperty("dailyItinerary")
    private List<DailyActivityPlan> dailyItinerary;

    @JsonProperty("budgetValidation")
    private BudgetValidationResult budgetValidation;

    @JsonProperty("replanCount")
    private int replanCount;

    @JsonProperty("executionTimeMs")
    private long executionTimeMs;
}
