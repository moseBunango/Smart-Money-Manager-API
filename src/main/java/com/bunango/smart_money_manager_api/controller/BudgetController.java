package com.bunango.smart_money_manager_api.controller;

import com.bunango.smart_money_manager_api.dto.BudgetRequest;
import com.bunango.smart_money_manager_api.dto.BudgetResponse;
import com.bunango.smart_money_manager_api.entity.Budget;
import com.bunango.smart_money_manager_api.entity.User;
import com.bunango.smart_money_manager_api.repository.BudgetRepository;
import com.bunango.smart_money_manager_api.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetRepository repo;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<BudgetResponse> all() {
        User user = currentUserService.requireCurrentUser();
        return repo.findByUserId(user.getId()).stream()
                .map(BudgetResponse::from)
                .toList();
    }

    @PostMapping
    public BudgetResponse save(@Valid @RequestBody BudgetRequest req) {
        User user = currentUserService.requireCurrentUser();
        Budget budget = Budget.builder()
                .category(req.getCategory())
                .monthlyLimit(req.getMonthlyLimit())
                .user(user)
                .build();
        return BudgetResponse.from(repo.save(budget));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        User user = currentUserService.requireCurrentUser();
        Budget b = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (b.getUser() == null || !user.getId().equals(b.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        repo.delete(b);
    }
}

