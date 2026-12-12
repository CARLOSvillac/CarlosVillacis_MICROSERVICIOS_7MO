package com.practica.svc.orders.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderRequest {
    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotBlank(message = "El usuarioId es obligatorio")
    private Long userId;
}