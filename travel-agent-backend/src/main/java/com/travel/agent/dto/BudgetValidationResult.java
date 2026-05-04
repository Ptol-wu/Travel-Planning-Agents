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
public class BudgetValidationResult {

    @JsonProperty("passed")
    private boolean passed;

    @JsonProperty("totalCost")
    private double totalCost;

    @JsonProperty("budget")
    private double budget;

    @JsonProperty("overBudgetPercentage")
    private double overBudgetPercentage;

    @JsonProperty("breakdown")
    private BudgetBreakdown breakdown;

    @JsonProperty("recommendation")
    private String recommendation;
}
