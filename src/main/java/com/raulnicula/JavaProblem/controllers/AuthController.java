package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.AuthResponse;
import com.raulnicula.JavaProblem.dtos.RegisterRequest;
import com.raulnicula.JavaProblem.model.AppUser;
import com.raulnicula.JavaProblem.services.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AppUserService userService;
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        AppUser user = userService.register(req.username(), req.email(), req.password(), req.role());
        return toResponse(user);
    }

    private AuthResponse toResponse(AppUser u) {
        return new AuthResponse(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name());
    }
}