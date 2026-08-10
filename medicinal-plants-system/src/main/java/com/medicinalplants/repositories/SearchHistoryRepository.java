package com.medicinalplants.repositories;

import com.medicinalplants.models.SearchHistory;
import com.medicinalplants.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findTop10ByOrderByCreatedAtDesc();
    List<SearchHistory> findBySearchTypeOrderByCreatedAtDesc(String searchType);

    List<SearchHistory> findByUserOrderByCreatedAtDesc(User user);
    List<SearchHistory> findByUserAndSearchTypeOrderByCreatedAtDesc(User user, String searchType);
}