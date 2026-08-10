package com.bunango.smart_money_manager_api.controller;

import com.bunango.smart_money_manager_api.dto.TransactionRequest;
import com.bunango.smart_money_manager_api.dto.TransactionResponse;
import com.bunango.smart_money_manager_api.entity.Transaction;
import com.bunango.smart_money_manager_api.entity.User;
import com.bunango.smart_money_manager_api.repository.TransactionRepository;
import com.bunango.smart_money_manager_api.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRepository repo;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<TransactionResponse> all(){
        User user = currentUserService.requireCurrentUser();
        return repo.findByUserId(user.getId()).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @PostMapping
    public TransactionResponse save(@Valid @RequestBody TransactionRequest req){
        User user = currentUserService.requireCurrentUser();

        Transaction t = Transaction.builder()
                .amount(req.getAmount())
                .category(req.getCategory())
                .description(req.getDescription())
                .type(req.getType())
                .date(req.getDate())
                .user(user)
                .build();

        if(t.getCategory()==null || t.getCategory().isBlank()){
            t.setCategory(autoCategory(t.getDescription()));
        }

        return TransactionResponse.from(repo.save(t));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        User user = currentUserService.requireCurrentUser();
        Transaction t = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (t.getUser() == null || !user.getId().equals(t.getUser().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        repo.delete(t);
    }

    private String autoCategory(String desc){

        if(desc==null) return "Other";

        desc = desc.toLowerCase();

        if(desc.contains("uber") || desc.contains("bolt")) return "Transport";
        if(desc.contains("salary")) return "Income";
        if(desc.contains("kfc") || desc.contains("food")) return "Food";

        return "Other";
    }
}
