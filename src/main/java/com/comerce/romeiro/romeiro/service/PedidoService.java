package com.comerce.romeiro.romeiro.service;

import com.comerce.romeiro.romeiro.dto.CarrinhoDto;
import com.comerce.romeiro.romeiro.dto.EnderecoDto;
import com.comerce.romeiro.romeiro.dto.ItemPedidoDto;
import com.comerce.romeiro.romeiro.dto.PedidoCreateDto;
import com.comerce.romeiro.romeiro.dto.PedidoDto;
import com.comerce.romeiro.romeiro.model.Cliente;
import com.comerce.romeiro.romeiro.model.Endereco;
import com.comerce.romeiro.romeiro.model.ItemPedido;
import com.comerce.romeiro.romeiro.model.Pedido;
import com.comerce.romeiro.romeiro.model.Produto;
import com.comerce.romeiro.romeiro.model.StatusPedido;
import com.comerce.romeiro.romeiro.repository.ClienteRepository;
import com.comerce.romeiro.romeiro.repository.EnderecoRepository;
import com.comerce.romeiro.romeiro.repository.PedidoRepository;
import com.comerce.romeiro.romeiro.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final EnderecoRepository enderecoRepository;
    private final CarrinhoService carrinhoService;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                         ProdutoRepository produtoRepository, EnderecoRepository enderecoRepository,
                         CarrinhoService carrinhoService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.enderecoRepository = enderecoRepository;
        this.carrinhoService = carrinhoService;
    }

    @Transactional
    public PedidoDto finalizarPedido(String username, PedidoCreateDto pedidoCreateDto) {
        Cliente cliente = clienteRepository.findByUsuarioUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado."));

        Endereco enderecoEntrega = enderecoRepository.findById(pedidoCreateDto.getEnderecoId())
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado."));
        if (!enderecoEntrega.getCliente().getId().equals(cliente.getId())) {
            throw new IllegalArgumentException("O endereço de entrega não pertence ao cliente logado.");
        }

        CarrinhoDto carrinho = carrinhoService.visualizarCarrinho(username);
        if (carrinho.getItens().isEmpty()) {
            throw new IllegalStateException("O carrinho está vazio.");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setValorTotal(carrinho.getValorTotal());
        pedido.setEnderecoEntrega(enderecoEntrega);

        List<ItemPedido> itensPedido = new ArrayList<>();
        for (com.comerce.romeiro.romeiro.dto.ItemCarrinhoDto itemCarrinho : carrinho.getItens()) {
            Produto produto = produtoRepository.findById(itemCarrinho.getProdutoId())
                    .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado: " + itemCarrinho.getNomeProduto()));

            if (produto.getQuantidadeEstoque() < itemCarrinho.getQuantidade()) {
                throw new IllegalStateException("Estoque insuficiente para o produto: " + produto.getNome());
            }

            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - itemCarrinho.getQuantidade());
            produtoRepository.save(produto);

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setPedido(pedido);
            itemPedido.setProduto(produto);
            itemPedido.setQuantidade(itemCarrinho.getQuantidade());
            itemPedido.setPrecoUnitario(itemCarrinho.getPrecoUnitario()); 
            itensPedido.add(itemPedido);
        }

        pedido.setItens(itensPedido);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        carrinhoService.limparCarrinho(username);

        return toDto(pedidoSalvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> listarMeusPedidos(String username) {
        List<Pedido> pedidos = pedidoRepository.findAllByClienteUsuarioUsernameOrderByDataPedidoDesc(username);
        return pedidos.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PedidoDto buscarPedidoPorId(String username, Long pedidoId) {
        Pedido pedido = pedidoRepository.findByIdAndClienteUsuarioUsername(pedidoId, username)
                .orElseThrow(() -> new EntityNotFoundException("Pedido não encontrado ou não pertence ao usuário."));
        return toDto(pedido);
    }

    private PedidoDto toDto(Pedido pedido) {
        Endereco endereco = pedido.getEnderecoEntrega();
        PedidoDto dto = new PedidoDto();
        dto.setId(pedido.getId());
        dto.setDataPedido(pedido.getDataPedido());
        dto.setStatus(pedido.getStatus());
        dto.setValorTotal(pedido.getValorTotal());
        dto.setNomeCliente(pedido.getCliente().getNome());
        dto.setEnderecoEntrega(toEnderecoDto(endereco));
        dto.setItens(pedido.getItens().stream().map(this::toItemPedidoDto).collect(Collectors.toList()));
        return dto;
    }

    private ItemPedidoDto toItemPedidoDto(ItemPedido item) {
        ItemPedidoDto dto = new ItemPedidoDto();
        dto.setProdutoId(item.getProduto().getId());
        dto.setNomeProduto(item.getProduto().getNome());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        dto.setSubtotal(item.getPrecoUnitario().multiply(new java.math.BigDecimal(item.getQuantidade())));
        return dto;
    }

    private EnderecoDto toEnderecoDto(Endereco endereco) {
        EnderecoDto dto = new EnderecoDto();
        dto.setId(endereco.getId());
        dto.setLogradouro(endereco.getLogradouro());
        dto.setNumero(endereco.getNumero());
        dto.setComplemento(endereco.getComplemento());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setEstado(endereco.getEstado());
        dto.setCep(endereco.getCep());
        return dto;
    }
}