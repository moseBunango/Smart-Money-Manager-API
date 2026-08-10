package com.bunango.smart_money_manager_api.dto;

import com.bunango.smart_money_manager_api.entity.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TransactionRequest {

    @NotNull
    @Positive
    private Double amount;

    private String category;
    private String description;

    @NotNull
    private TransactionType type;

    @NotNull
    private LocalDate date;
}

