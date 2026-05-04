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
public class DestinationAnalysisReport {

    @JsonProperty("destinationName")
    private String destinationName;

    @JsonProperty("overview")
    private String overview;

    @JsonProperty("bestTravelSeason")
    private String bestTravelSeason;

    @JsonProperty("mustVisitAttractions")
    private List<String> mustVisitAttractions;

    @JsonProperty("recommendedActivities")
    private List<String> recommendedActivities;

    @JsonProperty("weatherForecast")
    private String weatherForecast;

    @JsonProperty("culturalNotes")
    private List<String> culturalNotes;

    @JsonProperty("safetyTips")
    private List<String> safetyTips;

    @JsonProperty("averageDailyBudget")
    private double averageDailyBudget;
}
