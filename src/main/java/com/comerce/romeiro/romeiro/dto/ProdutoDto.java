package com.comerce.romeiro.romeiro.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.comerce.romeiro.romeiro.model.Produto;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ProdutoDto extends ItemCatalogoDto {

    private String marca;
    @NotNull(message = "O ID da categoria é obrigatório.")
    private Long categoriaId;
    private String categoriaNome;
    private BigDecimal desconto;
    private String imagemUrl;

    /**
     * Converte uma entidade Produto para ProdutoDto.
     *
     * @param produto A entidade a ser convertida.
     * @return O DTO correspondente.
     */
    public static ProdutoDto fromEntity(Produto produto) {
        return ProdutoDto.builder()
                .id(produto.getId())
                .nome(produto.getNome())
                .descricao(produto.getDescricao())
                .preco(produto.getPreco())
                .marca(produto.getMarca())
                .categoriaId(produto.getCategoria() != null ? produto.getCategoria().getId() : null)
                .categoriaNome(produto.getCategoria() != null ? produto.getCategoria().getNome() : null)
                .desconto(produto.getDesconto())
                .imagemUrl(produto.getImagemData() != null ? "/produtos/" + produto.getId() + "/imagem" : null)
                .build();
    }
}
