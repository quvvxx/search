package com.example.search.domain.school.service;

import com.example.search.domain.school.dto.SchoolSearchResponse;
import com.example.search.domain.school.entity.School;
import com.example.search.domain.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchoolSearchService {

    private static final int MAX_RESULTS = 20;

    private final SchoolRepository schoolRepository;

    @Transactional(readOnly = true)
    public List<SchoolSearchResponse> search(String keyword) {
        String word = keyword.strip();
        if (word.isEmpty()) {
            return List.of();
        }

        long start = System.nanoTime();
        List<School> schools = schoolRepository.search(escapeLike(word), Limit.of(MAX_RESULTS));
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        log.info("LIKE 검색 keyword={}, {}건, {}ms", word, schools.size(), elapsedMs);

        return schools.stream()
                .map(SchoolSearchResponse::from)
                .toList();
    }

    private String escapeLike(String word) {
        return word.replace("!", "!!")
                .replace("%", "!%").replace("_", "!_");
    }
}
