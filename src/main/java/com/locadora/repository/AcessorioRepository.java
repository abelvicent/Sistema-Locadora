package com.locadora.repository;

import com.locadora.model.Acessorio;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acesso a dados de Acessorio. */
public interface AcessorioRepository extends JpaRepository<Acessorio, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
