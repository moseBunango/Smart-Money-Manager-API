package com.bunango.smart_money_manager_api.dto;

import com.bunango.smart_money_manager_api.entity.Transaction;
import com.bunango.smart_money_manager_api.entity.TransactionType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class TransactionResponse {
    Long id;
    Double amount;
    String category;
    String description;
    TransactionType type;
    LocalDate date;

    public static TransactionResponse from(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .category(t.getCategory())
                .description(t.getDescription())
                .type(t.getType())
                .date(t.getDate())
                .build();
    }
}

