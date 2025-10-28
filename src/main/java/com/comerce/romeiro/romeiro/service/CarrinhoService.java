package com.comerce.romeiro.romeiro.service;

import com.comerce.romeiro.romeiro.dto.AddItemCarrinhoDto;
import com.comerce.romeiro.romeiro.dto.CarrinhoDto;
import com.comerce.romeiro.romeiro.dto.ItemCarrinhoDto;
import com.comerce.romeiro.romeiro.model.Produto;
import com.comerce.romeiro.romeiro.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CarrinhoService {

    // Armazena os carrinhos em memória. A chave é o username do cliente.
    private final Map<String, List<ItemCarrinhoDto>> carrinhos = new ConcurrentHashMap<>();
    private final ProdutoRepository produtoRepository;

    public CarrinhoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public CarrinhoDto adicionarItem(String username, AddItemCarrinhoDto itemDto) {
        Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado com ID: " + itemDto.getProdutoId()));

        if (produto.getQuantidadeEstoque() < itemDto.getQuantidade()) {
            throw new IllegalArgumentException("Estoque insuficiente para o produto: " + produto.getNome());
        }

        List<ItemCarrinhoDto> carrinho = carrinhos.computeIfAbsent(username, k -> new ArrayList<>());

        Optional<ItemCarrinhoDto> itemExistente = carrinho.stream()
                .filter(item -> item.getProdutoId().equals(itemDto.getProdutoId()))
                .findFirst();

        if (itemExistente.isPresent()) {
            ItemCarrinhoDto item = itemExistente.get();
            int novaQuantidade = item.getQuantidade() + itemDto.getQuantidade();
            if (produto.getQuantidadeEstoque() < novaQuantidade) {
                throw new IllegalArgumentException("Estoque insuficiente para a quantidade total solicitada.");
            }
            item.setQuantidade(novaQuantidade);
        } else {
            ItemCarrinhoDto novoItem = new ItemCarrinhoDto();
            novoItem.setProdutoId(produto.getId());
            novoItem.setNomeProduto(produto.getNome());
            novoItem.setQuantidade(itemDto.getQuantidade());
            novoItem.setPrecoUnitario(produto.getPreco());
            carrinho.add(novoItem);
        }

        return visualizarCarrinho(username);
    }

    public CarrinhoDto removerItem(String username, Long produtoId) {
        List<ItemCarrinhoDto> carrinho = carrinhos.get(username);
        if (carrinho != null) {
            carrinho.removeIf(item -> item.getProdutoId().equals(produtoId));
        }
        return visualizarCarrinho(username);
    }

    public CarrinhoDto visualizarCarrinho(String username) {
        List<ItemCarrinhoDto> carrinhoItens = carrinhos.getOrDefault(username, new ArrayList<>());
        CarrinhoDto carrinhoDto = new CarrinhoDto();

        // Recalcula os subtotais
        List<ItemCarrinhoDto> itensAtualizados = carrinhoItens.stream().map(item -> {
            item.setSubtotal(item.getPrecoUnitario().multiply(new BigDecimal(item.getQuantidade())));
            return item;
        }).collect(Collectors.toList());

        carrinhoDto.setItens(itensAtualizados);
        carrinhoDto.setValorTotal(calcularValorTotal(itensAtualizados));
        carrinhoDto.setQuantidadeTotalItens(calcularQuantidadeTotal(itensAtualizados));

        return carrinhoDto;
    }

    /**
     * Limpa o carrinho de um usuário. Útil após a finalização de um pedido.
     * @param username O nome de usuário do cliente.
     */
    public void limparCarrinho(String username) {
        carrinhos.remove(username);
    }

    private BigDecimal calcularValorTotal(List<ItemCarrinhoDto> itens) {
        return itens.stream()
                .map(ItemCarrinhoDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int calcularQuantidadeTotal(List<ItemCarrinhoDto> itens) {
        return itens.stream()
                .mapToInt(ItemCarrinhoDto::getQuantidade)
                .sum();
    }
}