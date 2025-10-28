package com.comerce.romeiro.romeiro.repository;

import com.comerce.romeiro.romeiro.model.Endereco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnderecoRepository extends JpaRepository<Endereco, Long> {}