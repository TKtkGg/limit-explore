package com.example.backend.service.gamestate.session;

public enum GameSessionStatus {
    // ゲーム中
    ACTIVE,

    // ゲーム終了済み、ランキング未登録
    FINISHED,

    // ランキング登録ずみ
    SCORE_REGISTERED
}
