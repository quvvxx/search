package com.example.search.domain.school.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record NeisResponse(List<Section> schoolInfo) {

    public record Section(List<Row> row) {
    }

    public record Row(
            @JsonProperty("SD_SCHUL_CODE") String schoolCode,
            @JsonProperty("SCHUL_NM") String name,
            @JsonProperty("SCHUL_KND_SC_NM") String kind,
            @JsonProperty("ORG_RDNMA") String address
    ) {
    }
}
