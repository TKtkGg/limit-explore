package com.example.backend.exception;

public class GameStateConflictException extends RuntimeException {
    public GameStateConflictException(String message) {
        super(message);
    }
}
