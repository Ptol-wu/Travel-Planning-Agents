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
public class ProgressMessage {

    @JsonProperty("requestId")
    private String requestId;

    @JsonProperty("stage")
    private String stage;

    @JsonProperty("agentName")
    private String agentName;

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("progress")
    private int progress;

    @JsonProperty("timestamp")
    private long timestamp;
}
