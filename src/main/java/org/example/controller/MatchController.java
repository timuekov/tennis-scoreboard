package org.example.controller;

import org.example.dto.AddPointRequest;
import org.example.dto.CreateMatchRequest;
import org.example.dto.CreateMatchResponse;
import org.example.dto.MatchScoreResponse;
import org.example.mapper.MatchScoreMapper;
import org.example.model.Match;
import org.example.service.MatchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
public class MatchController {

    private final MatchService matchService;

    private final MatchScoreMapper matchScoreMapper;


    public MatchController(MatchService matchService, MatchScoreMapper matchScoreMapper) {
        this.matchService = matchService;
        this.matchScoreMapper = matchScoreMapper;
    }

    @PostMapping(value = "/matches")
    @ResponseStatus(value = HttpStatus.CREATED)
    public CreateMatchResponse createMatch(@RequestBody CreateMatchRequest createMatchRequest) {

        UUID id =  matchService.createMatch(createMatchRequest.getFirstPlayerName(), createMatchRequest.getSecondPlayerName());

        CreateMatchResponse response = new CreateMatchResponse(id);

        return response;

    }

    @GetMapping(value = "/matches/{uuid}")
    public MatchScoreResponse getMatch(@PathVariable("uuid") UUID uuid) {
        Match match = matchService.getMatchByUuid(uuid);
        return  matchScoreMapper.toResponse(match);
    }


    @PostMapping("/matches/{uuid}/point")
    public MatchScoreResponse addPoint(@PathVariable("uuid") UUID uuid, @RequestBody AddPointRequest request) {

        Match match = matchService.addPointToMatch(uuid, request.getName());
        return matchScoreMapper.toResponse(match);

    }
}
