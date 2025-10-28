package com.comerce.romeiro.romeiro.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public abstract class ItemCatalogoDto {

    private Long id;
    @NotBlank(message = "O nome não pode ser vazio.")
    @Size(max = 255, message = "O nome não pode exceder 255 caracteres.")
    private String nome;
    @Size(max = 1000, message = "A descrição não pode exceder 1000 caracteres.")
    private String descricao;
    @NotNull(message = "O preço é obrigatório.")
    @Positive(message = "O preço deve ser um valor positivo.")
    private BigDecimal preco;
}
