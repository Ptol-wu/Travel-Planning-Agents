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
public class TravelPlanStrategy {

    @JsonProperty("transportationPreference")
    private String transportationPreference;

    @JsonProperty("hotelPreference")
    private String hotelPreference;

    @JsonProperty("activityPreference")
    private String activityPreference;

    @JsonProperty("dailyBudgetAllocation")
    private DailyBudgetAllocation dailyBudgetAllocation;

    @JsonProperty("itineraryOverview")
    private String itineraryOverview;

    @JsonProperty("specialConsiderations")
    private List<String> specialConsiderations;
}
