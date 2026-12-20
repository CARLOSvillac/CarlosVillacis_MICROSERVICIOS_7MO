package com.practica.svc.orders.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.practica.svc.orders.dto.OrderRequest;
import com.practica.svc.orders.service.OrderService;

import jakarta.validation.Valid;

@RestController
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Map<String, String> createOrder(@Valid @RequestBody OrderRequest dto) {
        return orderService.createOrder(dto);
    }

    @GetMapping("/{id}")
    public Map<String, Object> retrieveOrder(@PathVariable String id) {
        return orderService.retrieveOrder(id);
    }
    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("servicio: ", "svc-orders", "estado:", "Ok"); }
}