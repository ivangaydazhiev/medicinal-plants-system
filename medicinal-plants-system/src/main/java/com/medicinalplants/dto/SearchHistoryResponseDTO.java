package com.medicinalplants.dto;

import java.time.LocalDateTime;

public class SearchHistoryResponseDTO {
    private Long id;
    private String searchType;
    private String queryText;
    private int resultsCount;
    private LocalDateTime createdAt;

    public SearchHistoryResponseDTO(Long id, String searchType, String queryText,
                                    int resultsCount, LocalDateTime createdAt) {
        this.id = id;
        this.searchType = searchType;
        this.queryText = queryText;
        this.resultsCount = resultsCount;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getSearchType() { return searchType; }
    public String getQueryText() { return queryText; }
    public int getResultsCount() { return resultsCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}