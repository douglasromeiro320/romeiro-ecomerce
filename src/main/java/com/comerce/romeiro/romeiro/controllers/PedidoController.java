package com.comerce.romeiro.romeiro.controllers;

import com.comerce.romeiro.romeiro.dto.PedidoCreateDto;
import com.comerce.romeiro.romeiro.dto.PedidoDto;
import com.comerce.romeiro.romeiro.service.PedidoService;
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
@RequestMapping("/pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Operation(summary = "Finaliza a compra e cria um novo pedido a partir do carrinho")
    @PostMapping
    public ResponseEntity<PedidoDto> finalizarPedido(@AuthenticationPrincipal UserDetails userDetails,
                                                     @Valid @RequestBody PedidoCreateDto pedidoCreateDto) {
        PedidoDto pedidoFinalizado = pedidoService.finalizarPedido(userDetails.getUsername(), pedidoCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoFinalizado);
    }

    @Operation(summary = "Lista o histórico de pedidos do cliente logado")
    @GetMapping
    public ResponseEntity<List<PedidoDto>> listarMeusPedidos(@AuthenticationPrincipal UserDetails userDetails) {
        List<PedidoDto> pedidos = pedidoService.listarMeusPedidos(userDetails.getUsername());
        return ResponseEntity.ok(pedidos);
    }

    @Operation(summary = "Busca um pedido específico do cliente logado pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<PedidoDto> buscarPedidoPorId(@AuthenticationPrincipal UserDetails userDetails,
                                                       @PathVariable Long id) {
        PedidoDto pedido = pedidoService.buscarPedidoPorId(userDetails.getUsername(), id);
        return ResponseEntity.ok(pedido);
    }
}