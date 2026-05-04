package com.travel.agent.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TravelPlanHistoryResponse {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("destination")
    private String destination;

    @JsonProperty("departure")
    private String departure;

    @JsonProperty("travelDate")
    private String travelDate;

    @JsonProperty("durationDays")
    private Integer durationDays;

    @JsonProperty("budget")
    private Double budget;

    @JsonProperty("totalCost")
    private Double totalCost;

    @JsonProperty("status")
    private String status;

    @JsonProperty("executionTimeMs")
    private Long executionTimeMs;

    @JsonProperty("createdAt")
    private String createdAt;
}
