package com.example.backend.dto.shop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ShopRequest {
    @NotBlank 
    @Size(max = 50)
    private String name;

    public ShopRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
