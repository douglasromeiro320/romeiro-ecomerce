package com.comerce.romeiro.romeiro.dto;

import com.comerce.romeiro.romeiro.model.StatusPedido;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PedidoDto {
    private Long id;
    private LocalDateTime dataPedido;
    private StatusPedido status;
    private BigDecimal valorTotal;
    private String nomeCliente;
    private EnderecoDto enderecoEntrega;
    private List<ItemPedidoDto> itens;
}