package org.example.mapper;

import org.example.dto.FinishedMatchResponse;
import org.example.entity.MatchEntity;
import org.springframework.stereotype.Component;

@Component
public class FinishedMatchMapper {

    public FinishedMatchResponse toResponse(MatchEntity matchEntity) {

        String player1 = matchEntity.getPlayer1().getName();
        String player2 = matchEntity.getPlayer2().getName();
        String winner = matchEntity.getWinner().getName();

        FinishedMatchResponse finishedMatchResponse = new FinishedMatchResponse(player1, player2, winner);

        return finishedMatchResponse;
    }


}
