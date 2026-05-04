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
public class BudgetBreakdown {

    @JsonProperty("transportation")
    private double transportation;

    @JsonProperty("accommodation")
    private double accommodation;

    @JsonProperty("activities")
    private double activities;

    @JsonProperty("food")
    private double food;

    @JsonProperty("miscellaneous")
    private double miscellaneous;
}
