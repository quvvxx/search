package com.example.search.domain.school.dto;

import com.example.search.domain.school.entity.School;

public record SchoolSearchResponse(
        Long id,
        String name,
        String kind,
        String address
) {

    public static SchoolSearchResponse from(School school) {
        return new SchoolSearchResponse(
                school.getId(),
                school.getName(),
                school.getKind(),
                school.getAddress()
        );
    }
}
