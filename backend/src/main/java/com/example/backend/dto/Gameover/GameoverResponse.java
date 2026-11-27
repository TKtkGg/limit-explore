package com.example.backend.dto.Gameover;

public class GameoverResponse {
    private int score;

    // 再読み込み時にランキング登録済み画面を復元するため
    private boolean scoreRegistered;

    // ログインユーザーのみ登録ボタンを有効にするため
    private boolean scoreEligible;

    public GameoverResponse(
        int score,
        boolean scoreRegistered,
        boolean scoreEligible
    ) {
        this.score = score;
        this.scoreRegistered = scoreRegistered;
        this.scoreEligible = scoreEligible;
    }

    public int getScore() {
        return score;
    }

    public boolean isScoreRegistered() {
        return scoreRegistered;
    }

    public boolean isScoreEligible() {
        return scoreEligible;
    }
}
