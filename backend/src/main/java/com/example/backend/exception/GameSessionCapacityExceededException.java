package com.example.backend.exception;

public class GameSessionCapacityExceededException extends RuntimeException {
    public GameSessionCapacityExceededException() {
        super("現在ゲームを開始できません。しばらくしてから再試行してください。");
    }
}
