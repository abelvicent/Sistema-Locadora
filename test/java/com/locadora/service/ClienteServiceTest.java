package com.locadora.service;

import com.locadora.dto.ClienteRequest;
import com.locadora.dto.ClienteResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Cliente;
import com.locadora.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void deveCriarClienteFormatandoCpfQuandoNaoExiste() {
        ClienteRequest request = new ClienteRequest(
                "Ana Souza", "11122233344", "ana@email.com", "(85) 98888-1111");

        when(repository.existsByCpf("111.222.333-44")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        ClienteResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("111.222.333-44", response.cpf());
        assertEquals("Ana Souza", response.nome());
    }

    @Test
    void deveLancarExcecaoAoCriarClienteComCpfDuplicado() {
        ClienteRequest request = new ClienteRequest(
                "Ana Souza", "111.222.333-44", "ana@email.com", "(85) 98888-1111");

        when(repository.existsByCpf("111.222.333-44")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarClienteInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarClienteQuandoCpfNaoPertenceAOutro() {
        Cliente existente = new Cliente("Ana Souza", "111.222.333-44", "ana@email.com", "1111");
        existente.setId(1L);

        ClienteRequest request = new ClienteRequest(
                "Ana Paula", "11122233344", "anapaula@email.com", "2222");

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByCpfAndIdNot("111.222.333-44", 1L)).thenReturn(false);

        ClienteResponse response = service.atualizar(1L, request);

        assertEquals("Ana Paula", response.nome());
        assertEquals("anapaula@email.com", response.email());
        assertEquals("111.222.333-44", response.cpf());
    }

    @Test
    void deveExcluirClienteExistente() {
        Cliente cliente = new Cliente("Ana Souza", "111.222.333-44", "ana@email.com", "1111");
        cliente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(cliente));

        service.excluir(1L);

        verify(repository).delete(cliente);
    }
}
