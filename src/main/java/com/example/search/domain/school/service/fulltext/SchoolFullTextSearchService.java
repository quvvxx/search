package com.example.search.domain.school.service.fulltext;

import com.example.search.domain.school.dto.SchoolSearchResponse;
import com.example.search.domain.school.entity.School;
import com.example.search.domain.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchoolFullTextSearchService {

    private static final int MAX_RESULTS = 20;
    private static final int MIN_WORD_LENGTH = 2; // MySQL ngram_token_size와 같은 값
    private static final String SPECIAL_CHARACTERS = "[^\\p{L}\\p{N}]+"; // 글자와 숫자를 제외한 모든 문자

    private static final Set<String> SCHOOL_KINDS = Set.of("초등학교", "중학교", "고등학교", "특수학교", "학교");
    private static final Map<String, String> SCHOOL_ABBREVIATIONS = Map.ofEntries(
            Map.entry("여중", "여자중학교"),
            Map.entry("여고", "여자고등학교"),
            Map.entry("여상", "여자상업고등학교"),
            Map.entry("외고", "외국어고등학교"),
            Map.entry("과고", "과학고등학교"),
            Map.entry("예고", "예술고등학교"),
            Map.entry("체고", "체육고등학교"),
            Map.entry("공고", "공업고등학교"),
            Map.entry("상고", "상업고등학교"),
            Map.entry("농고", "농업고등학교"),
            Map.entry("마고", "마이스터고등학교"),
            Map.entry("소마고", "소프트웨어마이스터고등학교")
    );

    private final SchoolRepository schoolRepository;

    @Cacheable("schoolSearch")
    @Transactional(readOnly = true)
    public List<SchoolSearchResponse> search(String keyword) {
        List<String> words = extractWords(keyword);
        if (words.isEmpty()) {
            return List.of();
        }

        String cleanKeyword = String.join(" ", words);
        boolean isKindOnly = SCHOOL_KINDS.contains(cleanKeyword);

        String kind = extractKind(cleanKeyword);
        List<String> nameWords = extractWords(cleanKeyword.replace(kind, " "));
        if (kind.isEmpty() || nameWords.isEmpty()) {
            kind = null;
            nameWords = words;
        }

        String query = "+" + String.join(" +", nameWords);
        String nameKeyword =  nameWords.get(nameWords.size() - 1);
        String joinedKeyword = cleanKeyword.replace(" ", "");

        long start = System.nanoTime();
        List<School> schools = isKindOnly
                ? schoolRepository.findByKindOrderByNameAscIdAsc(cleanKeyword, Limit.of(MAX_RESULTS))
                : schoolRepository.searchByFullText(query, nameKeyword, joinedKeyword, kind, Limit.of(MAX_RESULTS));
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        log.info("{} 검색 keyword={}, {}건, {}ms", isKindOnly ? "학교 종류" : "풀텍스트", cleanKeyword, schools.size(), elapsedMs);

        if (schools.isEmpty()) {
            String fullKeyword = words.stream()
                    .map(this::expandAbbreviation).collect(Collectors.joining(" "));

            if (!fullKeyword.equals(cleanKeyword)) return search(fullKeyword);
        }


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

    private String extractKind(String keyword) {
        return SCHOOL_KINDS.stream().filter(keyword::contains).findFirst().orElse("");
    }

    private String expandAbbreviation(String keyword) {
        for (String abbreviation : SCHOOL_ABBREVIATIONS.keySet()) {
            keyword = keyword.replace(abbreviation, SCHOOL_ABBREVIATIONS.get(abbreviation));
        }
        return keyword;
    }
}
