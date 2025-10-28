package com.comerce.romeiro.romeiro.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoriaDto {

    private Long id;
    private String nome;
    private List<ProdutoDto> produtoDto;
}
