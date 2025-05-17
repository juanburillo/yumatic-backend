package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public User register() {
        return userService.register(null);
    }

    @PostMapping("/login")
    public String login() {
        return userService.login(null);
    }

}
