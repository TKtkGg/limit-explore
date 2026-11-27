package com.example.backend.dto.card;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CardRequest {
    @NotBlank 
    @Size(max = 50)
    private String cardName;

    public CardRequest() {}

    public CardRequest(String cardName) {
        this.cardName = cardName;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }
}
