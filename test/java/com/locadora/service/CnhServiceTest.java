package com.locadora.service;

import com.locadora.dto.CnhRequest;
import com.locadora.dto.CnhResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Cliente;
import com.locadora.model.Cnh;
import com.locadora.repository.CnhRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CnhServiceTest {

    @Mock
    private CnhRepository repository;

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private CnhService service;

    @Test
    void deveCriarCnhSincronizandoCliente() {
        Cliente cliente = new Cliente("Bruno Lima", "222.333.444-55", "bruno@email.com", "9999");
        cliente.setId(1L);

        CnhRequest request = new CnhRequest(
                "12345678901", "ab", LocalDate.of(2029, 12, 31), 1L);

        when(repository.existsByNumero("12345678901")).thenReturn(false);
        when(repository.existsByClienteId(1L)).thenReturn(false);
        when(clienteService.buscarEntidade(1L)).thenReturn(cliente);
        when(repository.save(any(Cnh.class))).thenAnswer(inv -> {
            Cnh c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CnhResponse response = service.criar(request);

        assertEquals(10L, response.id());
        assertEquals("AB", response.categoria());
        assertEquals(1L, response.clienteId());
        assertNotNull(cliente.getCnh());
    }

    @Test
    void deveLancarExcecaoAoCriarCnhComNumeroDuplicado() {
        CnhRequest request = new CnhRequest(
                "12345678901", "B", LocalDate.of(2029, 12, 31), 1L);

        when(repository.existsByNumero("12345678901")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoClienteJaPossuiCnh() {
        CnhRequest request = new CnhRequest(
                "12345678901", "B", LocalDate.of(2029, 12, 31), 1L);

        when(repository.existsByNumero("12345678901")).thenReturn(false);
        when(repository.existsByClienteId(1L)).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarCnhInexistente() {
        when(repository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(50L));
    }

    @Test
    void deveAtualizarCnhETransferirParaNovoCliente() {
        Cliente antigoCliente = new Cliente("Antigo", "111.111.111-11", "antigo@email.com", "111");
        antigoCliente.setId(1L);

        Cliente novoCliente = new Cliente("Novo", "222.222.222-22", "novo@email.com", "222");
        novoCliente.setId(2L);

        Cnh cnh = new Cnh("12345678901", "B", LocalDate.of(2028, 1, 1), antigoCliente);
        cnh.setId(5L);
        antigoCliente.setCnh(cnh);

        CnhRequest request = new CnhRequest("12345678901", "ab", LocalDate.of(2030, 5, 10), 2L);

        when(repository.findById(5L)).thenReturn(Optional.of(cnh));
        when(repository.existsByNumeroAndIdNot("12345678901", 5L)).thenReturn(false);
        when(repository.existsByClienteIdAndIdNot(2L, 5L)).thenReturn(false);
        when(clienteService.buscarEntidade(2L)).thenReturn(novoCliente);

        CnhResponse response = service.atualizar(5L, request);

        assertEquals(2L, response.clienteId());
        assertEquals("AB", response.categoria());
        assertNull(antigoCliente.getCnh());
        assertEquals(cnh, novoCliente.getCnh());
    }

    @Test
    void deveDesvincularClienteEExcluirCnh() {
        Cliente cliente = new Cliente("Bruno Lima", "222.333.444-55", "bruno@email.com", "9999");
        cliente.setId(1L);
        Cnh cnh = new Cnh("12345678901", "B", LocalDate.of(2029, 12, 31), cliente);
        cnh.setId(5L);
        cliente.setCnh(cnh);

        when(repository.findById(5L)).thenReturn(Optional.of(cnh));

        service.excluir(5L);

        assertNull(cliente.getCnh());
        verify(repository).delete(cnh);
    }
}
