package com.example.backend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GameStoppedException.class)
    public ResponseEntity<Map<String, Object>> handleGameStoppedException(GameStoppedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage(), "stopped", true));
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSessionNotFoundException(SessionNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentialsException(InvalidCredentialsException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateEmailException(DuplicateEmailException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(GameSessionCapacityExceededException.class)
    public ResponseEntity<Map<String, Object>> handleGameSessionCapacityExceeded(
        GameSessionCapacityExceededException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .header(HttpHeaders.RETRY_AFTER, "60")
            .body(Map.of(
                "message",
                "現在ゲームを開始できません。しばらくしてから再試行してください。"
            ));
    }

    @ExceptionHandler(InvalidGameActionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidGameAction(
        InvalidGameActionException exception
    ) {
        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "message",
                exception.getMessage()
            ));
    }

    @ExceptionHandler(GameStateConflictException.class)
    public ResponseEntity<Map<String, Object>> handleGameStateConflict(
        GameStateConflictException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "message",
                exception.getMessage()
            ));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> handleDataAccessException(
        DataAccessException exception
    ) {
        logger.error("Database operation failed", exception);

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of(
                "message",
                "サーバー内部でエラーが発生しました。時間をおいて再度お試しください。"
            ));
    }
}