package org.example.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateMatchRequest {
    private final String firstPlayerName;
    private final String secondPlayerName;

    @JsonCreator
    public CreateMatchRequest(@JsonProperty(value = "firstPlayerName") String firstPlayerName, @JsonProperty(value = "secondPlayerName") String secondPlayerName) {
        this.firstPlayerName = firstPlayerName;
        this.secondPlayerName = secondPlayerName;
    }


    public String getFirstPlayerName() {
        return firstPlayerName;
    }

    public String getSecondPlayerName() {
        return secondPlayerName;
    }
}
