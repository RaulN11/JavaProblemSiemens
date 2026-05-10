package com.raulnicula.JavaProblem.dtos;

import com.raulnicula.JavaProblem.model.UserRole;

public record RegisterRequest(String username, String email, String password, UserRole role) {}
