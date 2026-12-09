package com.locadora.config;

import com.locadora.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private AcessorioRepository acessorioRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CnhRepository cnhRepository;

    @InjectMocks
    private DataLoader dataLoader;

    @Test
    void devePopularDadosQuandoBancoEstiverVazio() {
        when(categoriaRepository.count()).thenReturn(0L);
        when(veiculoRepository.count()).thenReturn(0L);
        when(acessorioRepository.count()).thenReturn(0L);
        when(clienteRepository.count()).thenReturn(0L);
        when(cnhRepository.count()).thenReturn(0L);
        when(categoriaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(acessorioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        dataLoader.run();

        verify(categoriaRepository, times(3)).save(any());
        verify(acessorioRepository, times(4)).save(any());
        verify(veiculoRepository, times(5)).save(any());
        verify(clienteRepository, times(3)).save(any());
        verify(cnhRepository, times(3)).save(any());
    }

    @Test
    void deveIgnorarCargaInicialQuandoBancoJaPossuiDados() {
        when(categoriaRepository.count()).thenReturn(1L);

        dataLoader.run();

        verify(categoriaRepository, never()).save(any());
        verify(veiculoRepository, never()).save(any());
        verify(acessorioRepository, never()).save(any());
        verify(clienteRepository, never()).save(any());
        verify(cnhRepository, never()).save(any());
    }
}
