package com.bunango.smart_money_manager_api.controller;

import com.bunango.smart_money_manager_api.entity.Transaction;
import com.bunango.smart_money_manager_api.entity.TransactionType;
import com.bunango.smart_money_manager_api.entity.User;
import com.bunango.smart_money_manager_api.repository.TransactionRepository;
import com.bunango.smart_money_manager_api.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final TransactionRepository repo;
    private final CurrentUserService currentUserService;

    @GetMapping("/summary")
    public Map<String,Double> summary(){

        User user = currentUserService.requireCurrentUser();
        List<Transaction> list = repo.findByUserId(user.getId());

        double income = list.stream()
                .filter(t->t.getType()== TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount).sum();

        double expense = list.stream()
                .filter(t->t.getType()==TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount).sum();

        return Map.of(
                "income", income,
                "expense", expense,
                "balance", income-expense
        );
    }
}