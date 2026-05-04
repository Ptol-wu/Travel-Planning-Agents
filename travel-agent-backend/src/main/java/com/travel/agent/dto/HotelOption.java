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
public class HotelOption {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("starRating")
    private int starRating;

    @JsonProperty("location")
    private String location;

    @JsonProperty("pricePerNight")
    private double pricePerNight;

    @JsonProperty("amenities")
    private java.util.List<String> amenities;

    @JsonProperty("rating")
    private double rating;

    @JsonProperty("reviewCount")
    private int reviewCount;
}
