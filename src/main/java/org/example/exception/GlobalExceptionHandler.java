package org.example.exception;

import org.springframework.http.HttpStatus;
import org.example.dto.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException (IllegalArgumentException e) {

        ErrorResponse response = new ErrorResponse(e.getMessage());

        return response;
    }

    @ExceptionHandler(MatchNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleMatchNotFoundException (MatchNotFoundException e) {
        return new ErrorResponse(e.getMessage());
    }
}
