package com.bunango.smart_money_manager_api.controller;

import com.bunango.smart_money_manager_api.entity.User;
import com.bunango.smart_money_manager_api.repository.UserRepository;
import com.bunango.smart_money_manager_api.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    @DeleteMapping
    public Map<String, String> deleteAccount() {
        User user = currentUserService.requireCurrentUser();
        userRepository.delete(user);
        return Map.of("message", "Account deleted");
    }
}

