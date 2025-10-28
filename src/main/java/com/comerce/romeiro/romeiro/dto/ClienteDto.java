package com.comerce.romeiro.romeiro.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClienteDto {
    private Long id;
    private String nome;
    private String cpf;
    private String username;
    private List<EnderecoDto> enderecos;
}