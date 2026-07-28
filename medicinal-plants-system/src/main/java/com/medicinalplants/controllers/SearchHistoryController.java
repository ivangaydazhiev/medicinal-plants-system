package com.medicinalplants.controllers;

import com.medicinalplants.models.SearchHistory;
import com.medicinalplants.services.SearchHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class SearchHistoryController {

    private final SearchHistoryService searchHistoryService;

    public SearchHistoryController(
            SearchHistoryService searchHistoryService) {
        this.searchHistoryService = searchHistoryService;
    }

    @GetMapping
    public List<SearchHistory> getRecentHistory() {
        return searchHistoryService.getRecent();
    }

    @GetMapping("/{type}")
    public List<SearchHistory> getHistoryByType(
            @PathVariable String type) {
        return searchHistoryService.getByType(type);
    }
}