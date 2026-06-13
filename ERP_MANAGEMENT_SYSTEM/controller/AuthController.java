package com.example.ERP_MANAGEMENT_SYSTEM.controller;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.AuthDtos;
import com.example.ERP_MANAGEMENT_SYSTEM.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService service;

    public AuthController(UserService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public AuthDtos.UserResponse login(@Valid @RequestBody AuthDtos.LoginRequest request,
                                       HttpSession session) {
        AuthDtos.UserResponse user = service.login(request);
        session.setAttribute("userId", user.userId());
        session.setAttribute("role", user.role().name());
        return user;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.UserResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return service.register(request);
    }

    @GetMapping("/me")
    public AuthDtos.UserResponse me(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("Not authenticated.");
        }
        return service.toResponse(service.findEntity((Long) userId));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        session.invalidate();
    }
}
