package com.locadora.service;

import com.locadora.dto.AcessorioRequest;
import com.locadora.dto.AcessorioResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Acessorio;
import com.locadora.model.Veiculo;
import com.locadora.repository.AcessorioRepository;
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
class AcessorioServiceTest {

    @Mock
    private AcessorioRepository repository;

    @InjectMocks
    private AcessorioService service;

    @Test
    void deveCriarAcessorioQuandoNomeNaoExiste() {
        AcessorioRequest request = new AcessorioRequest("GPS", new BigDecimal("15.00"));
        when(repository.existsByNomeIgnoreCase("GPS")).thenReturn(false);
        when(repository.save(any(Acessorio.class))).thenAnswer(inv -> {
            Acessorio a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AcessorioResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("GPS", response.nome());
        assertEquals(new BigDecimal("15.00"), response.valorAdicional());
        verify(repository).save(any(Acessorio.class));
    }

    @Test
    void deveLancarExcecaoAoCriarAcessorioComNomeDuplicado() {
        AcessorioRequest request = new AcessorioRequest("GPS", new BigDecimal("15.00"));
        when(repository.existsByNomeIgnoreCase("GPS")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarAcessorioComSucesso() {
        Acessorio existente = new Acessorio("GPS Antigo", new BigDecimal("10.00"));
        existente.setId(1L);
        AcessorioRequest request = new AcessorioRequest("GPS Novo", new BigDecimal("15.00"));

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByNomeIgnoreCaseAndIdNot("GPS Novo", 1L)).thenReturn(false);

        AcessorioResponse response = service.atualizar(1L, request);

        assertEquals("GPS Novo", response.nome());
        assertEquals(new BigDecimal("15.00"), response.valorAdicional());
    }

    @Test
    void deveDesvincularDosVeiculosEExcluirAcessorio() {
        Acessorio gps = new Acessorio("GPS", new BigDecimal("15.00"));
        gps.setId(1L);

        Veiculo veiculo = new Veiculo();
        veiculo.adicionarAcessorio(gps);

        when(repository.findById(1L)).thenReturn(Optional.of(gps));

        service.excluir(1L);

        assertFalse(veiculo.getAcessorios().contains(gps));
        assertFalse(gps.getVeiculos().contains(veiculo));
        verify(repository).delete(gps);
    }
}
