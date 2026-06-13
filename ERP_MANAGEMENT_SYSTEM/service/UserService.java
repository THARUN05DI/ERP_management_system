package com.example.ERP_MANAGEMENT_SYSTEM.service;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.AuthDtos;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.User;
import com.example.ERP_MANAGEMENT_SYSTEM.exception.ResourceNotFoundException;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthDtos.UserResponse register(AuthDtos.RegisterRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(User.Role.USER);
        return toResponse(repository.save(user));
    }

    public AuthDtos.UserResponse login(AuthDtos.LoginRequest request) {
        User user = repository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return toResponse(user);
    }

    public List<AuthDtos.UserResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public AuthDtos.UserResponse save(Long id, User input) {
        User user = id == null ? new User() : findEntity(id);
        if (id == null && repository.existsByEmailIgnoreCase(input.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        user.setUsername(input.getUsername().trim());
        user.setEmail(input.getEmail().trim().toLowerCase());
        user.setRole(input.getRole() == null ? User.Role.USER : input.getRole());
        if (input.getPassword() != null && !input.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(input.getPassword()));
        } else if (id == null) {
            throw new IllegalArgumentException("Password is required.");
        }
        return toResponse(repository.save(user));
    }

    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    public long count() {
        return repository.count();
    }

    public User findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public AuthDtos.UserResponse toResponse(User user) {
        return new AuthDtos.UserResponse(
                user.getUserId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
