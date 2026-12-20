package com.practica.svc.orders.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotNull(message = "El usuarioId es obligatorio")
    private Long userId;
    
}