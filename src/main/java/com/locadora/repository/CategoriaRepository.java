package com.locadora.repository;

import com.locadora.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acesso a dados de Categoria. */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
