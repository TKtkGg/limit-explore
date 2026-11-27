package com.example.backend.dto.move;

import com.example.backend.domain.SelectedRoute;

import jakarta.validation.constraints.NotNull;

public class MoveRequest {
    @NotNull 
    private SelectedRoute routeType;

    public MoveRequest() {}

    public MoveRequest(SelectedRoute routeType) {
        this.routeType = routeType;
    }

    public SelectedRoute getRouteType() {
        return routeType;
    }

    public void setRouteType(SelectedRoute routeType) {
        this.routeType = routeType;
    }
}