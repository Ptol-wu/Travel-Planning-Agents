package com.travel.agent.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyActivityPlan {

    @JsonProperty("day")
    private int day;

    @JsonProperty("date")
    private String date;

    @JsonProperty("theme")
    private String theme;

    @JsonProperty("activities")
    private java.util.List<ActivityItem> activities;

    @JsonProperty("totalCost")
    private double totalCost;
}
