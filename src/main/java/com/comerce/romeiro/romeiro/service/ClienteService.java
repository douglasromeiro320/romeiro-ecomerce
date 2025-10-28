package com.comerce.romeiro.romeiro.service;

import com.comerce.romeiro.romeiro.dto.ClienteDto;
import com.comerce.romeiro.romeiro.dto.ClienteUpdateDto;
import com.comerce.romeiro.romeiro.dto.EnderecoCreateDto;
import com.comerce.romeiro.romeiro.dto.EnderecoDto;
import com.comerce.romeiro.romeiro.dto.ViaCepResponseDto;
import com.comerce.romeiro.romeiro.model.Cliente;
import com.comerce.romeiro.romeiro.model.Endereco;
import com.comerce.romeiro.romeiro.repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final EnderecoService enderecoService;

    public ClienteService(ClienteRepository clienteRepository, EnderecoService enderecoService) {
        this.clienteRepository = clienteRepository;
        this.enderecoService = enderecoService;
    }

    @Transactional(readOnly = true)
    public ClienteDto getMeuPerfil(String username) {
        Cliente cliente = findClienteByUsername(username);
        return toClienteDto(cliente);
    }

    @Transactional
    public ClienteDto updateMeuPerfil(String username, ClienteUpdateDto clienteUpdateDto) {
        Cliente cliente = findClienteByUsername(username);
        cliente.setNome(clienteUpdateDto.getNome());
        Cliente clienteAtualizado = clienteRepository.save(cliente);
        return toClienteDto(clienteAtualizado);
    }

    @Transactional(readOnly = true)
    public List<EnderecoDto> getMeusEnderecos(String username) {
        Cliente cliente = findClienteByUsername(username);
        return cliente.getEnderecos().stream()
                .map(this::toEnderecoDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public EnderecoDto addEndereco(String username, EnderecoCreateDto enderecoCreateDto) {
        Cliente cliente = findClienteByUsername(username);

        ViaCepResponseDto cepResponse = enderecoService.buscarEnderecoPorCep(enderecoCreateDto.getCep());

        Endereco novoEndereco = new Endereco();
        novoEndereco.setCep(cepResponse.getCep());
        novoEndereco.setLogradouro(cepResponse.getLogradouro());
        novoEndereco.setBairro(cepResponse.getBairro());
        novoEndereco.setCidade(cepResponse.getCidade());
        novoEndereco.setEstado(cepResponse.getEstado());
        novoEndereco.setNumero(enderecoCreateDto.getNumero());
        novoEndereco.setComplemento(enderecoCreateDto.getComplemento());
        novoEndereco.setCliente(cliente); // Associa o endereço ao cliente

        cliente.getEnderecos().add(novoEndereco);

        clienteRepository.save(cliente);

        return toEnderecoDto(cliente.getEnderecos().get(cliente.getEnderecos().size() - 1));
    }

    private Cliente findClienteByUsername(String username) {
        return clienteRepository.findByUsuarioUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado para o usuário: " + username));
    }

    private ClienteDto toClienteDto(Cliente cliente) {
        ClienteDto dto = new ClienteDto();
        dto.setId(cliente.getId());
        dto.setNome(cliente.getNome());
        dto.setCpf(cliente.getCpf());
        dto.setUsername(cliente.getUsuario().getUsername());
        dto.setEnderecos(cliente.getEnderecos().stream().map(this::toEnderecoDto).collect(Collectors.toList()));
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