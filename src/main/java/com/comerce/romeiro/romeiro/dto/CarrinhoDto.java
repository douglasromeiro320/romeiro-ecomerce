package com.comerce.romeiro.romeiro.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class CarrinhoDto {
    private List<ItemCarrinhoDto> itens = new ArrayList<>();
    private BigDecimal valorTotal;
    private int quantidadeTotalItens;
}