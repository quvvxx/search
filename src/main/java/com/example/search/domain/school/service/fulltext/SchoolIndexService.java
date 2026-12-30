package com.example.search.domain.school.service.fulltext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchoolIndexService {

    private static final String INDEX_NAME = "ft_schools";
    private static final String EXISTS_SQL = """
            SELECT COUNT(*) FROM information_schema.statistics
            WHERE table_schema = DATABASE() AND table_name = 'schools' AND index_name = ?
            """;
    private static final String CREATE_SQL =
            "CREATE FULLTEXT INDEX " + INDEX_NAME + " ON schools (name, chosung, address) WITH PARSER ngram";

    private final JdbcTemplate jdbcTemplate;

    public void createIfNotExists() {
        if (exists()) {
            return;
        }

        jdbcTemplate.execute(CREATE_SQL);
        log.info("인덱스가 생성되었습니다.");
    }

    private boolean exists() {
        Integer count = jdbcTemplate.queryForObject(EXISTS_SQL, Integer.class, INDEX_NAME);
        return count != null && count > 0;
    }
}