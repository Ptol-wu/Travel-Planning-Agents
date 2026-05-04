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
public class TravelPlanRequest {

    @JsonProperty("departure")
    private String departure;

    @JsonProperty("destination")
    private String destination;

    @JsonProperty("budget")
    private double budget;

    @JsonProperty("durationDays")
    private int durationDays;

    @JsonProperty("travelDate")
    private String travelDate;
}
