package com.medicinalplants.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")

public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "search_type")
    private String searchType;

    @Column(name = "query_text")
    private String queryText;

    @Column(name = "results_count")
    private int resultsCount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;


    public SearchHistory() {}

    public SearchHistory(String searchType,
                         String queryText,
                         int resultsCount) {
        this.searchType = searchType;
        this.queryText = queryText;
        this.resultsCount = resultsCount;
    }

    public Long getId() { return id; }
    public String getSearchType() { return searchType; }
    public void setSearchType(String searchType) {
        this.searchType = searchType;
    }
    public String getQueryText() { return queryText; }
    public void setQueryText(String queryText) {
        this.queryText = queryText;
    }
    public int getResultsCount() { return resultsCount; }
    public void setResultsCount(int resultsCount) {
        this.resultsCount = resultsCount;
    }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}