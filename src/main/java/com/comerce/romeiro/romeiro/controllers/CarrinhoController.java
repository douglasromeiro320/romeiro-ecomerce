package com.comerce.romeiro.romeiro.controllers;

import com.comerce.romeiro.romeiro.dto.AddItemCarrinhoDto;
import com.comerce.romeiro.romeiro.dto.CarrinhoDto;
import com.comerce.romeiro.romeiro.service.CarrinhoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carrinho")
@SecurityRequirement(name = "bearerAuth")
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    public CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService;
    }

    @Operation(summary = "Visualiza o carrinho de compras do usuário logado")
    @GetMapping
    public ResponseEntity<CarrinhoDto> visualizarCarrinho(@AuthenticationPrincipal UserDetails userDetails) {
        CarrinhoDto carrinho = carrinhoService.visualizarCarrinho(userDetails.getUsername());
        return ResponseEntity.ok(carrinho);
    }

    @Operation(summary = "Adiciona um item ao carrinho de compras")
    @PostMapping("/itens")
    public ResponseEntity<CarrinhoDto> adicionarItem(@AuthenticationPrincipal UserDetails userDetails,
                                                     @Valid @RequestBody AddItemCarrinhoDto itemDto) {
        CarrinhoDto carrinhoAtualizado = carrinhoService.adicionarItem(userDetails.getUsername(), itemDto);
        return ResponseEntity.ok(carrinhoAtualizado);
    }

    @Operation(summary = "Remove um item do carrinho de compras")
    @DeleteMapping("/itens/{produtoId}")
    public ResponseEntity<CarrinhoDto> removerItem(@AuthenticationPrincipal UserDetails userDetails,
                                                   @PathVariable Long produtoId) {
        CarrinhoDto carrinhoAtualizado = carrinhoService.removerItem(userDetails.getUsername(), produtoId);
        return ResponseEntity.ok(carrinhoAtualizado);
    }
}