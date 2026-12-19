package org.example.controller;

import org.example.dto.AddPointRequest;
import org.example.dto.CreateMatchRequest;
import org.example.dto.CreateMatchResponse;
import org.example.dto.FinishedMatchResponse;
import org.example.dto.FinishedMatchesResponse;
import org.example.dto.MatchScoreResponse;
import org.example.entity.MatchEntity;
import org.example.mapper.FinishedMatchMapper;
import org.example.mapper.MatchScoreMapper;
import org.example.model.Match;
import org.example.service.FinishedMatchPersistenceService;
import org.example.service.MatchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@RestController
public class MatchController {

    private final MatchService matchService;

    private final MatchScoreMapper matchScoreMapper;
    private final FinishedMatchPersistenceService finishedMatchPersistenceService;
    private final FinishedMatchMapper finishedMatchMapper;


    public MatchController(MatchService matchService, MatchScoreMapper matchScoreMapper,
                           FinishedMatchPersistenceService finishedMatchPersistenceService,
                           FinishedMatchMapper finishedMatchMapper) {
        this.matchService = matchService;
        this.matchScoreMapper = matchScoreMapper;
        this.finishedMatchPersistenceService = finishedMatchPersistenceService;
        this.finishedMatchMapper = finishedMatchMapper;
    }

    @PostMapping(value = "/matches")
    @ResponseStatus(value = HttpStatus.CREATED)
    public CreateMatchResponse createMatch(@RequestBody CreateMatchRequest createMatchRequest) {

        UUID id = matchService.createMatch(createMatchRequest.getFirstPlayerName(), createMatchRequest.getSecondPlayerName());

        CreateMatchResponse response = new CreateMatchResponse(id);

        return response;

    }

    @GetMapping("/matches")
    public FinishedMatchesResponse getFinishedMatches(@RequestParam(value = "page", defaultValue = "1") int page,
                                                      @RequestParam(value = "player_name", required = false) String playerName) {

        int pageSize = 10;

        List<MatchEntity> matchEntityList;
        long totalMatches;

        if (page < 1) {
            throw new IllegalArgumentException("Page number must be greater than or equal to 1");
        }

        if (playerName == null) {
            matchEntityList = finishedMatchPersistenceService.findAllFinishedMatches(page - 1, pageSize);
            totalMatches = finishedMatchPersistenceService.countAllFinishedMatches();
        } else {
            matchEntityList = finishedMatchPersistenceService.findFinishedMatchesByPlayerName(playerName, page - 1, pageSize);
            totalMatches = finishedMatchPersistenceService.countFinishedMatchesByPlayerName(playerName);
        }

        int totalPages = (int) Math.ceil((double) totalMatches / pageSize);


        List<FinishedMatchResponse> finishedMatchesResponses = new ArrayList<>();

        for (MatchEntity matchEntity : matchEntityList) {

            FinishedMatchResponse finishedMatchesResponse = finishedMatchMapper.toResponse(matchEntity);
            finishedMatchesResponses.add(finishedMatchesResponse);
        }


        return new FinishedMatchesResponse(finishedMatchesResponses, page, totalPages);

    }

    @GetMapping(value = "/matches/{uuid}")
    public MatchScoreResponse getMatch(@PathVariable("uuid") UUID uuid) {
        Match match = matchService.getMatchByUuid(uuid);
        return matchScoreMapper.toResponse(match);
    }


    @PostMapping("/matches/{uuid}/point")
    public MatchScoreResponse addPoint(@PathVariable("uuid") UUID uuid, @RequestBody AddPointRequest request) {

        Match match = matchService.addPointToMatch(uuid, request.getName());
        return matchScoreMapper.toResponse(match);

    }
}
