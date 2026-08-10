package com.bunango.smart_money_manager_api.repository;

import com.bunango.smart_money_manager_api.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget,Long> {
    List<Budget> findByUserId(Long userId);
}