package com.example.search.domain.school.util;

import org.springframework.stereotype.Component;

@Component
public class ChosungExtractor {

    private static final String CHOSUNG = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ";

    public String extract(String text){
        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()){
            boolean isHangle = c >= '가' && '힣' >= c;
            result.append(isHangle ? CHOSUNG.charAt((c - '가') / 588) : c);
        }
        return result.toString();
    }
}
