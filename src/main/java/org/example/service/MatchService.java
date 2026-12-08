package org.example.service;

import com.fasterxml.jackson.databind.deser.DataFormatReaders;
import org.example.exception.MatchNotFoundException;
import org.example.model.Match;
import org.example.model.MatchStatus;
import org.example.model.Player;
import org.example.model.Score;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MatchService {

    private final CurrentMatchStorage currentMatchStorage;

    private final FinishedMatchPersistenceService finishedMatchPersistenceService;

    public MatchService(CurrentMatchStorage currentMatchStorage, FinishedMatchPersistenceService finishedMatchPersistenceService) {

        this.currentMatchStorage = currentMatchStorage;
        this.finishedMatchPersistenceService = finishedMatchPersistenceService;

    }


    public UUID createMatch(String name1, String name2) {

        if (name1 == null || name2 == null || name1.isBlank() || name2.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }

        if (name1.equals(name2)) {
            throw new IllegalArgumentException("Player names must be different");
        }

        Player player1 = new Player(name1);
        Player player2 = new Player(name2);

        Match match = new Match(player1, player2);

        UUID uuid = currentMatchStorage.addMatch(match);

        return uuid;


    }


    public Match getMatchByUuid(UUID uuid) {
        Match match = currentMatchStorage.getMatch(uuid);

        if (match == null) {

            throw new MatchNotFoundException("Match not found");
        }
        return match;

    }

    public Match addPointToMatch(UUID uuid, String playerName) {

        Match match = getMatchByUuid(uuid);

        Player player1 = match.getPlayer1();
        Player player2 = match.getPlayer2();

        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");

        }


        if (playerName.equals(player1.getName())) {

            match.addPoint(1);

        } else if (playerName.equals(player2.getName())) {
            match.addPoint(2);
        } else {
            throw new IllegalArgumentException("Player not found.");

        }

        if (match.getStatus() == MatchStatus.FINISHED) {
            finishedMatchPersistenceService.saveFinishedMatch(match);

            currentMatchStorage.removeMatch(uuid);

        }

        return match;
    }


}
