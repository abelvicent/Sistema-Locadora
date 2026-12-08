package com.locadora.repository;

import com.locadora.model.Cnh;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acesso a dados de Cnh. */
public interface CnhRepository extends JpaRepository<Cnh, Long> {

    boolean existsByNumero(String numero);

    boolean existsByNumeroAndIdNot(String numero, Long id);

    boolean existsByClienteId(Long clienteId);

    boolean existsByClienteIdAndIdNot(Long clienteId, Long id);
}
