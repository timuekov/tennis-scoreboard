package org.example.controller;

import org.example.dto.CreateMatchRequest;
import org.example.dto.CreateMatchResponse;
import org.example.service.MatchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
public class MatchController {

    private final MatchService matchService;


    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping(value = "/matches")
    @ResponseStatus(value = HttpStatus.CREATED)
    public CreateMatchResponse createMatch(@RequestBody CreateMatchRequest createMatchRequest) {

        UUID id =  matchService.createMatch(createMatchRequest.getFirstPlayerName(), createMatchRequest.getSecondPlayerName());

        CreateMatchResponse response = new CreateMatchResponse(id);

        return response;

    }
}
