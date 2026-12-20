package com.practica.svc.users.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.practica.svc.users.dto.UserRequest;
import com.practica.svc.users.service.UserService;

import jakarta.validation.Valid;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public Map<String, String> createUser(@Valid @RequestBody UserRequest dto) {
        return userService.createUser(dto);
    }

    @GetMapping("/{id}")
    public Map<String, Object> retrieveUser(@PathVariable Long id) {
        return userService.retrieveUser(id);
    }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("servicio: ", "svc-users", "estado:", "Ok"); }
}
