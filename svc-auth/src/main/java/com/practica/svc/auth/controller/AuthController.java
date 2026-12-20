package com.practica.svc.auth.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.practica.svc.auth.dto.CredentialRequest;
import com.practica.svc.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody CredentialRequest dto) {
        return authService.login(dto);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio: ", "svc-auth", "estado:", "Ok");
    }
}