package com.medicinalplants.services;

import com.medicinalplants.dto.SearchHistoryResponseDTO;
import com.medicinalplants.models.SearchHistory;
import com.medicinalplants.models.User;
import com.medicinalplants.repositories.SearchHistoryRepository;
import com.medicinalplants.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository repository;
    private final UserRepository userRepository;

    public SearchHistoryService(SearchHistoryRepository repository,
                                UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public void save(String searchType, String queryText, int resultsCount, User user) {
        SearchHistory history = new SearchHistory(searchType, queryText, resultsCount);
        history.setUser(user);
        repository.save(history);
    }


    public void save(String searchType, String queryText, int resultsCount, Long userId) {
        User user = (userId != null) ? userRepository.findById(userId).orElse(null) : null;
        save(searchType, queryText, resultsCount, user);
    }

    public List<SearchHistoryResponseDTO> getRecent() {
        return repository.findTop10ByOrderByCreatedAtDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<SearchHistoryResponseDTO> getByType(String searchType) {
        return repository.findBySearchTypeOrderByCreatedAtDesc(searchType.toUpperCase())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<SearchHistoryResponseDTO> getMyHistory(User user) {
        return repository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<SearchHistoryResponseDTO> getMyHistoryByType(User user, String searchType) {
        return repository.findByUserAndSearchTypeOrderByCreatedAtDesc(user, searchType.toUpperCase())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    private SearchHistoryResponseDTO toDto(SearchHistory h) {
        return new SearchHistoryResponseDTO(
                h.getId(), h.getSearchType(), h.getQueryText(), h.getResultsCount(), h.getCreatedAt());
    }
}