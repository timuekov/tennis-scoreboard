package org.example.dto;

public class FinishedMatchResponse {

    private final String firstPlayerName;
    private final String secondPlayerName;
    private final String winnerName;

    public FinishedMatchResponse(String firstPlayer, String secondPlayer, String winnerName) {
        this.firstPlayerName = firstPlayer;
        this.secondPlayerName = secondPlayer;
        this.winnerName = winnerName;
    }

    public String getFirstPlayerName() {
        return firstPlayerName;
    }

    public String getSecondPlayerName() {
        return secondPlayerName;
    }

    public String getWinnerName() {
        return winnerName;
    }
}
