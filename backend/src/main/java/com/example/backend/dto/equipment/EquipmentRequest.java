package com.example.backend.dto.equipment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EquipmentRequest {
    @NotBlank 
    @Size(max = 50)
    private String name;

    public EquipmentRequest() {}

    public EquipmentRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
