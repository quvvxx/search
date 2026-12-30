package com.example.search.domain.school.controller;

import com.example.search.domain.school.dto.SchoolSearchResponse;
import com.example.search.domain.school.service.fulltext.SchoolFullTextSearchService;
import com.example.search.domain.school.service.SchoolSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/search")
public class SearchController {

    private final SchoolSearchService schoolSearchService;
    private final SchoolFullTextSearchService fullTextSearchService;

    @GetMapping("/like")
    public List<SchoolSearchResponse> search(@RequestParam String keyword) {
        return schoolSearchService.search(keyword);
    }

    @GetMapping("/full-text")
    public List<SchoolSearchResponse> FullTextSearch(@RequestParam String keyword){
        return fullTextSearchService.search(keyword);
    }


}
