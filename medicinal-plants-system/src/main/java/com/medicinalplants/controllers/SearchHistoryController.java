package com.medicinalplants.controllers;

import com.medicinalplants.dto.SearchHistoryResponseDTO;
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
    public List<SearchHistoryResponseDTO> getRecentHistory() {
        return searchHistoryService.getRecent();
    }

    @GetMapping("/{type}")
    public List<SearchHistoryResponseDTO> getHistoryByType(
            @PathVariable String type) {
        return searchHistoryService.getByType(type);
    }
}