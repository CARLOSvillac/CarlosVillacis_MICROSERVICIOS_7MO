package com.practica.svc.auth.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.practica.svc.auth.Repository.CredentialRepository;
import com.practica.svc.auth.dto.CredentialRequest;

@Service
public class AuthService {

    @Autowired
    private CredentialRepository credentialRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    //Método que contiene la lógica de autenticación
    public Map<String, String> login(CredentialRequest dto) {
        return credentialRepository.findByUsername(dto.getUsername())
                .filter(c -> passwordEncoder.matches(dto.getPassword(), c.getPassword()))
                .map(c -> Map.of(
                        "token", "jwt-simulado" + System.currentTimeMillis(),
                        "mensaje", "Login Exitoso!"
                ))
                .orElse(Map.of("error", "Credenciales incorrectas"));
    }
}