package com.example.search.domain.school.service.fulltext;

import com.example.search.domain.school.dto.SchoolSearchResponse;
import com.example.search.domain.school.entity.School;
import com.example.search.domain.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchoolFullTextSearchService {

    private static final int MAX_RESULTS = 20;
    private static final int MIN_WORD_LENGTH = 2; // MySQL ngram_token_size와 같은 값
    private static final String SPECIAL_CHARACTERS = "[^\\p{L}\\p{N}]+"; // 글자와 숫자를 제외한 모든 문자

    private final SchoolRepository schoolRepository;

    @Transactional(readOnly = true)
    public List<SchoolSearchResponse> search(String keyword) {
        List<String> words = extractWords(keyword);
        if (words.isEmpty()) {
            return List.of();
        }

        String query = "+" + String.join(" +", words);
        String cleanKeyword = String.join(" ", words);

        long start = System.nanoTime();
        List<School> schools = schoolRepository.searchByFullText(query, cleanKeyword, Limit.of(MAX_RESULTS));
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        log.info("풀텍스트 검색 keyword={}, {}건, {}ms", cleanKeyword, schools.size(), elapsedMs);

        return schools.stream()
                .map(SchoolSearchResponse::from)
                .toList();
    }

    private List<String> extractWords(String keyword) {
        return Arrays.stream(keyword.replaceAll(SPECIAL_CHARACTERS, " ").split(" "))
                .filter(word -> word.length() >= MIN_WORD_LENGTH)
                .distinct()
                .toList();
    }
}
