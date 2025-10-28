package com.comerce.romeiro.romeiro.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemPedidoDto {
    private Long produtoId;
    private String nomeProduto;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
}