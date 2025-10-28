package com.comerce.romeiro.romeiro.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PedidoCreateDto {
    @NotNull(message = "O ID do endereço de entrega é obrigatório.")
    private Long enderecoId;
}