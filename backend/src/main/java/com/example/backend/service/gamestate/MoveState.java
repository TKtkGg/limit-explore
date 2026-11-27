package com.example.backend.service.gamestate;

import com.example.backend.domain.GamePhase;
import com.example.backend.domain.SelectedRoute;

public class MoveState {
    private int remainingSteps;
    private boolean stopped;
    private int currentLaps;
    private final int totalLaps = 3;
    private boolean cleared;
    private boolean isDefeatedBoss;
    private SelectedRoute routeType;
    private SelectedRoute[] routeOptions;
    private SelectedRoute[] randomRouteOptions;
    private GamePhase phase;

    public MoveState() {
        this.remainingSteps = 25;
        this.stopped = false;
        this.currentLaps = 1;
        this.cleared = false;
        this.isDefeatedBoss = false;
        this.routeType = null;
        this.routeOptions = new SelectedRoute[] {SelectedRoute.BATTLE, SelectedRoute.TREASURE, SelectedRoute.REST, SelectedRoute.CARD, SelectedRoute.SHOP};
        this.randomRouteOptions = null;
        this.phase = GamePhase.EXPLORE;
    }
    public int getRemainingSteps() {
        return remainingSteps;
    }
    public boolean isStopped() {
        return stopped;
    }
    public int getCurrentLaps() {
        return currentLaps;
    }
    public int getTotalLaps() {
        return totalLaps;
    }
    public boolean getCleared() {
        return cleared;
    }
    public boolean isDefeatedBoss() {
        return isDefeatedBoss;
    }
    public SelectedRoute getRouteType() {
        return routeType;
    }
    public SelectedRoute[] getRouteOptions() {
        return routeOptions;
    }
    public SelectedRoute[] getRandomRouteOptions() {
        return randomRouteOptions;
    }
    public GamePhase getPhase() {
        return phase;
    }

    public void setRemainingSteps(int remainingSteps) {
        this.remainingSteps = remainingSteps;
    }
    public void setStopped(boolean stopped) {
        this.stopped = stopped;
    }
    public void setCurrentLaps(int currentLaps) {
        this.currentLaps = currentLaps;
    }
    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }
    public void setDefeatedBoss(boolean isDefeatedBoss) {
        this.isDefeatedBoss = isDefeatedBoss;
    }
    public void setRouteType(SelectedRoute routeType) {
        this.routeType = routeType;
    }
    public void setRandomRouteOptions(SelectedRoute[] randomRouteOptions) {
        this.randomRouteOptions = randomRouteOptions;
    }
    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }
}