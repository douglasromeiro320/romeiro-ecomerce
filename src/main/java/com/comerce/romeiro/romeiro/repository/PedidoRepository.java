package com.comerce.romeiro.romeiro.repository;

import com.comerce.romeiro.romeiro.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByClienteUsuarioUsernameOrderByDataPedidoDesc(String username);
    Optional<Pedido> findByIdAndClienteUsuarioUsername(Long id, String username);
}