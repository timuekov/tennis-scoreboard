package org.example.dto;

import java.util.List;

public class FinishedMatchesResponse {

    private final List<FinishedMatchResponse> matches;
    private final int currentPage;
    private final int totalPages;

    public FinishedMatchesResponse(List<FinishedMatchResponse> matches, int currentPage, int totalPages) {
        this.matches = matches;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    public List<FinishedMatchResponse> getMatches() {
        return matches;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }


}
