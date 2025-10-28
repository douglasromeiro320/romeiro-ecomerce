package com.comerce.romeiro.romeiro.service;

import com.comerce.romeiro.romeiro.dto.ProdutoDto;
import com.comerce.romeiro.romeiro.model.Categoria;
import com.comerce.romeiro.romeiro.model.Produto;
import com.comerce.romeiro.romeiro.repository.CategoriaRepository;
import com.comerce.romeiro.romeiro.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public ProdutoDto salvarProduto(ProdutoDto produtoDto) {
        Categoria categoria = categoriaRepository.findById(produtoDto.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoria com ID " + produtoDto.getCategoriaId() + " não encontrada."));

        Produto produto = new Produto();
        produto.setNome(produtoDto.getNome());
        produto.setDescricao(produtoDto.getDescricao());
        produto.setPreco(produtoDto.getPreco());
        produto.setMarca(produtoDto.getMarca());
        produto.setDesconto(produtoDto.getDesconto());
        
        produto.setCategoria(categoria);

        Produto produtoSalvo = produtoRepository.save(produto);

        return ProdutoDto.fromEntity(produtoSalvo);
    }

    @Transactional(readOnly = true)
    public List<ProdutoDto> listarProdutos() {
        return produtoRepository.findAll().stream()
                .map(ProdutoDto::fromEntity) 
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public byte[] getImagemProduto(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Produto com ID " + id + " não encontrado."));
        return produto.getImagemData();
    }
}
