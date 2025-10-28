package com.comerce.romeiro.romeiro.controllers;

import com.comerce.romeiro.romeiro.dto.ClienteDto;
import com.comerce.romeiro.romeiro.dto.ClienteUpdateDto;
import com.comerce.romeiro.romeiro.dto.EnderecoCreateDto;
import com.comerce.romeiro.romeiro.dto.EnderecoDto;
import com.comerce.romeiro.romeiro.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@SecurityRequirement(name = "bearerAuth")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Operation(summary = "Busca o perfil do cliente logado")
    @GetMapping("/me")
    public ResponseEntity<ClienteDto> getMeuPerfil(@AuthenticationPrincipal UserDetails userDetails) {
        ClienteDto clienteDto = clienteService.getMeuPerfil(userDetails.getUsername());
        return ResponseEntity.ok(clienteDto);
    }

    @Operation(summary = "Atualiza o perfil do cliente logado")
    @PutMapping("/me")
    public ResponseEntity<ClienteDto> updateMeuPerfil(@AuthenticationPrincipal UserDetails userDetails,
                                                      @Valid @RequestBody ClienteUpdateDto clienteUpdateDto) {
        ClienteDto clienteAtualizado = clienteService.updateMeuPerfil(userDetails.getUsername(), clienteUpdateDto);
        return ResponseEntity.ok(clienteAtualizado);
    }

    @Operation(summary = "Lista os endereços do cliente logado")
    @GetMapping("/me/enderecos")
    public ResponseEntity<List<EnderecoDto>> getMeusEnderecos(@AuthenticationPrincipal UserDetails userDetails) {
        List<EnderecoDto> enderecos = clienteService.getMeusEnderecos(userDetails.getUsername());
        return ResponseEntity.ok(enderecos);
    }

    @Operation(summary = "Adiciona um novo endereço para o cliente logado")
    @PostMapping("/me/enderecos")
    public ResponseEntity<EnderecoDto> addEndereco(@AuthenticationPrincipal UserDetails userDetails,
                                                   @Valid @RequestBody EnderecoCreateDto enderecoCreateDto) {
        EnderecoDto novoEndereco = clienteService.addEndereco(userDetails.getUsername(), enderecoCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoEndereco);
    }
}