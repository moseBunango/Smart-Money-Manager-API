package com.bunango.smart_money_manager_api.dto;

import com.bunango.smart_money_manager_api.entity.Budget;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BudgetResponse {
    Long id;
    String category;
    Double monthlyLimit;

    public static BudgetResponse from(Budget b) {
        return BudgetResponse.builder()
                .id(b.getId())
                .category(b.getCategory())
                .monthlyLimit(b.getMonthlyLimit())
                .build();
    }
}

