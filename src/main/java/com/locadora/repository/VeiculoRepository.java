package com.locadora.repository;

import com.locadora.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acesso a dados de Veiculo. */
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);

    boolean existsByCategoriaId(Long categoriaId);

    List<Veiculo> findByCategoriaId(Long categoriaId);
}
