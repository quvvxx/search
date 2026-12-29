package com.example.search.domain.school.client;

import com.example.search.domain.school.dto.NeisResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.ArrayList;
import java.util.List;

@Component
public class NeisClient {

    private static final int PAGE_SIZE = 1000;
    private static final String NO_DATA = "INFO-200";

    private final RestClient restClient = RestClient.create("https://open.neis.go.kr");
    private final String apiKey;

    public NeisClient(@Value("${NEIS_API_KEY:}") String apiKey){
        this.apiKey = apiKey;
    }

    public List<NeisResponse.Row> getSchools() {
        List<NeisResponse.Row> schools = new ArrayList<>();
        List<NeisResponse.Row> rows;
        int page = 1;

        do {
            rows = getPage(page++);
            schools.addAll(rows);
        } while (rows.size() == PAGE_SIZE);

        return schools;
    }

    private List<NeisResponse.Row> getPage(int page){
        NeisResponse response = restClient.get()
                .uri("/hub/schoolInfo?Type=json&pIndex={page}&pSize={size}&KEY={key}", page, PAGE_SIZE, apiKey)
                .retrieve()
                .body(NeisResponse.class);

        if (response == null) {
            throw new IllegalStateException("NEIS API 응답이 비어 있습니다.");
        }

        if (response.schoolInfo() == null) {
            NeisResponse.Result result = response.result();
            if (result != null && NO_DATA.equals(result.code())) {
                return List.of();
            }
            throw new IllegalStateException("NEIS API 호출 실패: " + result);
        }

        return response.schoolInfo().get(1).row();
    }
}
