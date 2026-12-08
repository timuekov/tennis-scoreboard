package org.example.mapper;

import org.example.dto.MatchScoreResponse;
import org.example.dto.PlayerScoreResponse;
import org.example.model.Match;
import org.example.model.Player;
import org.example.model.Score;
import org.springframework.stereotype.Component;

@Component
public class MatchScoreMapper {

    public MatchScoreResponse toResponse(Match match) {


        Score score = match.getCurrentScore();

        boolean isTieBreak = score.getGames1() == 6 && score.getGames2() == 6;

        PlayerScoreResponse firstPlayer = toPlayerResponse((match.getPlayer1()), score.getPoints1(), score.getGames1(), score.getSets1(), isTieBreak);
        PlayerScoreResponse secondPlayer = toPlayerResponse((match.getPlayer2()), score.getPoints2(), score.getGames2(), score.getSets2(), isTieBreak);

        String winnerName = match.getWinner() != null ? match.getWinner().getName() : null;

        return new MatchScoreResponse(firstPlayer, secondPlayer, winnerName);

    }

    private PlayerScoreResponse toPlayerResponse(Player player, int points, int games, int sets, boolean isTieBreak) {

        String formattedPoints;

        if (isTieBreak) {
            formattedPoints = null;
        } else if (points == 50) {

            formattedPoints = "AD";
        } else {
            formattedPoints = String.valueOf(points);
        }

        Integer tieBreakPoints;

        if (isTieBreak) {
            tieBreakPoints = points;
        } else {
            tieBreakPoints = null;
        }

        return new PlayerScoreResponse(player.getName(), formattedPoints, games, sets, tieBreakPoints);

    }


}
