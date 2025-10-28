package com.comerce.romeiro.romeiro.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.comerce.romeiro.romeiro.model.Produto;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long>{

}
