package com.comerce.romeiro.romeiro.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Produto extends ItemCatalogo {

    private String marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(precision = 19, scale = 2)
    private BigDecimal desconto;

    @Column(nullable = false)
    private Integer quantidadeEstoque;

    @Lob
    @Column(name = "imagem_data", columnDefinition = "BLOB")
    private byte[] imagemData;

    @OneToMany(mappedBy = "produto")
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private List<ItemPedido> itensPedido = new ArrayList<>();
}
