package com.locadora.service;

import com.locadora.dto.CategoriaRequest;
import com.locadora.dto.CategoriaResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Categoria;
import com.locadora.repository.CategoriaRepository;
import com.locadora.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void deveCriarCategoriaQuandoNomeNaoExiste() {
        CategoriaRequest request = new CategoriaRequest("SUV", "Utilitários", new BigDecimal("189.90"));
        when(repository.existsByNomeIgnoreCase("SUV")).thenReturn(false);
        when(repository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CategoriaResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("SUV", response.nome());
        assertEquals(new BigDecimal("189.90"), response.valorDiaria());
        assertEquals(0, response.quantidadeVeiculos());
    }

    @Test
    void deveLancarExcecaoAoCriarCategoriaComNomeDuplicado() {
        CategoriaRequest request = new CategoriaRequest("SUV", "Utilitários", new BigDecimal("189.90"));
        when(repository.existsByNomeIgnoreCase("SUV")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarCategoriaInexistente() {
        when(repository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(10L));
    }

    @Test
    void deveAtualizarCategoriaQuandoNomeNaoPertenceAOutra() {
        Categoria existente = new Categoria("Econômico", "Compactos", new BigDecimal("89.90"));
        existente.setId(2L);
        CategoriaRequest request = new CategoriaRequest("Econômico Plus", "Compactos completos", new BigDecimal("99.90"));

        when(repository.findById(2L)).thenReturn(Optional.of(existente));
        when(repository.existsByNomeIgnoreCaseAndIdNot("Econômico Plus", 2L)).thenReturn(false);

        CategoriaResponse response = service.atualizar(2L, request);

        assertEquals("Econômico Plus", response.nome());
        assertEquals(new BigDecimal("99.90"), response.valorDiaria());
    }

    @Test
    void deveLancarExcecaoAoExcluirCategoriaComVeiculosVinculados() {
        Categoria categoria = new Categoria("SUV", "Utilitários", new BigDecimal("189.90"));
        categoria.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(categoria));
        when(veiculoRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.excluir(1L));
        verify(repository, never()).delete(any());
    }

    @Test
    void deveExcluirCategoriaSemVeiculosVinculados() {
        Categoria categoria = new Categoria("SUV", "Utilitários", new BigDecimal("189.90"));
        categoria.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(categoria));
        when(veiculoRepository.existsByCategoriaId(1L)).thenReturn(false);

        service.excluir(1L);

        verify(repository).delete(categoria);
    }
}
