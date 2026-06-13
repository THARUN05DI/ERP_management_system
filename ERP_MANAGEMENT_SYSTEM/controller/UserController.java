package com.example.ERP_MANAGEMENT_SYSTEM.controller;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.AuthDtos;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.User;
import com.example.ERP_MANAGEMENT_SYSTEM.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @GetMapping
    public List<AuthDtos.UserResponse> all() { return service.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.UserResponse create(@Valid @RequestBody User user) {
        return service.save(null, user);
    }

    @PutMapping("/{id}")
    public AuthDtos.UserResponse update(@PathVariable Long id, @RequestBody User user) {
        return service.save(id, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    @GetMapping("/count")
    public long count() { return service.count(); }
}
