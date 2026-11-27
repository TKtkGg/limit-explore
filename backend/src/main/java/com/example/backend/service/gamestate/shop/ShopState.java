package com.example.backend.service.gamestate.shop;

import java.util.ArrayList;
import java.util.List;

public class ShopState {
    private List<Merchandise> display;
    private boolean opened;

    public ShopState() {
        this.display = new ArrayList<>();
        this.opened = false;
    }

    public List<Merchandise> getDisplay() {
        return this.display;
    }

    public boolean isOpened() {
        return opened;
    }

    public void setDisplay(List<Merchandise> display) {
        this.display = display;
    }

    public void setOpened(boolean opened) {
        this.opened = opened;
    }
}
