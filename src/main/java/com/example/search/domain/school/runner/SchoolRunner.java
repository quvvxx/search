package com.example.search.domain.school.runner;

import com.example.search.domain.school.service.fulltext.SchoolIndexService;
import com.example.search.domain.school.service.SchoolSaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SchoolRunner implements ApplicationRunner {
    private final SchoolSaveService schoolSaveService;
    private final SchoolIndexService schoolIndexService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        schoolSaveService.saveIfEmpty();
        schoolIndexService.createIfNotExists();
    }
}
