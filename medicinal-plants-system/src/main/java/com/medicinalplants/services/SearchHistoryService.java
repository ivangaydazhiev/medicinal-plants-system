package com.medicinalplants.services;

import com.medicinalplants.models.SearchHistory;
import com.medicinalplants.models.User;
import com.medicinalplants.repositories.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository repository;

    public SearchHistoryService(SearchHistoryRepository repository) {
        this.repository = repository;
    }

    public void save(
            String searchType,
            String queryText,
            int resultsCount,
            User user
    ) {
        SearchHistory history =
                new SearchHistory(searchType, queryText, resultsCount);

        history.setUser(user);

        repository.save(history);
    }

    public List<SearchHistory> getRecent() {
        return repository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<SearchHistory> getByType(String searchType) {
        return repository.findBySearchTypeOrderByCreatedAtDesc(
                searchType.toUpperCase()
        );
    }
}

