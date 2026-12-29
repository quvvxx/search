package com.example.search.domain.school.repository;

import com.example.search.domain.school.entity.School;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SchoolBulkRepository {

    private static final int BATCH_SIZE = 1000;
    private static final String INSERT_SQL =
            "INSERT INTO schools (school_code, name, chosung, kind, address) VALUES (?, ?, ?, ?, ?)";

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void saveAll(List<School> schools) {
        jdbcTemplate.batchUpdate(INSERT_SQL, schools, BATCH_SIZE, (ps, school) -> {
            ps.setString(1, school.getSchoolCode());
            ps.setString(2, school.getName());
            ps.setString(3, school.getChosung());
            ps.setString(4, school.getKind());
            ps.setString(5, school.getAddress());
        });
    }
}
