package com.bunango.smart_money_manager_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BudgetRequest {
    @NotBlank
    private String category;

    @NotNull
    @Positive
    private Double monthlyLimit;
}

