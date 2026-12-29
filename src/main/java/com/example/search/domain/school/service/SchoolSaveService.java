package com.example.search.domain.school.service;

import com.example.search.domain.school.util.ChosungExtractor;
import com.example.search.domain.school.client.NeisClient;
import com.example.search.domain.school.dto.NeisResponse;
import com.example.search.domain.school.entity.School;
import com.example.search.domain.school.repository.SchoolBulkRepository;
import com.example.search.domain.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolSaveService {
    private final NeisClient neisClient;
    private final SchoolRepository schoolRepository;
    private final SchoolBulkRepository schoolBulkRepository;
    private final ChosungExtractor extractor;

    public void saveIfEmpty() {
        if (schoolRepository.count() > 0) {
            return;
        }

        List<School> schools = neisClient.getSchools().stream()
                .map(this::toSchool)
                .toList();

        schoolBulkRepository.saveAll(schools);
    }

    private School toSchool(NeisResponse.Row row) {

        String schoolCode = row.schoolCode() == null || row.schoolCode().isBlank() ? null : row.schoolCode();

        return School.builder()
                .schoolCode(schoolCode)
                .name(row.name())
                .chosung(extractor.extract(row.name()))
                .kind(row.kind())
                .address(row.address())
                .build();
    }
}
