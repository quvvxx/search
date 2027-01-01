package com.example.search.domain.school.repository;

import com.example.search.domain.school.entity.School;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SchoolRepository extends JpaRepository<School, Long> {

    @Query("""
            select s from School s
            where s.name like concat('%', :keyword, '%') escape '!'
               or s.chosung like concat('%', :keyword, '%') escape '!'
               or s.address like concat('%', :keyword, '%') escape '!'
            order by
                case when s.name like concat('%', :keyword, '%') escape '!'
                       or s.chosung like concat('%', :keyword, '%') escape '!'
                     then 0 else 1 end,
                s.name, s.id
            """)
    List<School> search(@Param("keyword") String keyword, Limit limit);

    @Query(value = """
            select * from schools
            where match(name, chosung, address)
                  against(:query in boolean mode)
              and (:kind is null or kind = :kind or locate(:kind, name) > 0)
            order by
                case
트                when locate(:joinedKeyword, name) = 1 then -2
                when name = concat(:keyword, :kind) then -1
                when locate(:keyword, name) = 1 or locate(:keyword, chosung) = 1 then 0
                when locate(:keyword, name) >= 3 or locate(:keyword, chosung) >= 3 then 1
                when locate(:keyword, address) > 0 then 2
                when locate(:keyword, name) > 0 or locate(:keyword, chosung) > 0 then 3
                else 4 end,
                name, id
            """, nativeQuery = true)
    List<School> searchByFullText(@Param("query") String query,
                                  @Param("keyword") String keyword,
                                  @Param("joinedKeyword") String joinedKeyword,
                                  @Param("kind") String kind, Limit limit);

    List<School> findByKindOrderByNameAscIdAsc(String kind, Limit limit);
}
