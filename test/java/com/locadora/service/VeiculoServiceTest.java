package com.locadora.service;

import com.locadora.dto.VeiculoRequest;
import com.locadora.dto.VeiculoResponse;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.exception.RegraNegocioException;
import com.locadora.model.Acessorio;
import com.locadora.model.Categoria;
import com.locadora.model.Veiculo;
import com.locadora.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository repository;

    @Mock
    private CategoriaService categoriaService;

    @Mock
    private AcessorioService acessorioService;

    @InjectMocks
    private VeiculoService service;

    @Test
    void deveCriarVeiculoNormalizandoPlacaEDefinindoDisponivelPorPadrao() {
        Categoria categoria = new Categoria("SUV", "Utilitários", new BigDecimal("189.90"));
        categoria.setId(1L);

        VeiculoRequest request = new VeiculoRequest(
                "abc-1d23", "Compass", "Jeep", 2024, "Preto", null, 1L, null);

        when(repository.existsByPlaca("ABC1D23")).thenReturn(false);
        when(categoriaService.buscarEntidade(1L)).thenReturn(categoria);
        when(repository.save(any(Veiculo.class))).thenAnswer(inv -> {
            Veiculo v = inv.getArgument(0);
            v.setId(1L);
            return v;
        });

        VeiculoResponse response = service.criar(request);

        assertEquals(1L, response.id());
        assertEquals("ABC1D23", response.placa());
        assertTrue(response.disponivel());
        assertEquals("SUV", response.categoriaNome());
    }

    @Test
    void deveLancarExcecaoAoCriarVeiculoComPlacaDuplicada() {
        VeiculoRequest request = new VeiculoRequest(
                "ABC1D23", "Compass", "Jeep", 2024, "Preto", true, 1L, null);

        when(repository.existsByPlaca("ABC1D23")).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarVeiculoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveAtualizarVeiculoESubstituirAcessorios() {
        Categoria categoria = new Categoria("SUV", "Utilitários", new BigDecimal("189.90"));
        categoria.setId(1L);

        Acessorio gps = new Acessorio("GPS", new BigDecimal("15.00"));
        gps.setId(2L);

        Veiculo existente = new Veiculo();
        existente.setId(1L);
        existente.setPlaca("ABC1D23");
        existente.setCategoria(categoria);

        VeiculoRequest request = new VeiculoRequest(
                "abc1d23", "Compass Longitude", "Jeep", 2024, "Prata", false, 1L, List.of(2L));

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByPlacaAndIdNot("ABC1D23", 1L)).thenReturn(false);
        when(categoriaService.buscarEntidade(1L)).thenReturn(categoria);
        when(acessorioService.buscarEntidade(2L)).thenReturn(gps);

        VeiculoResponse response = service.atualizar(1L, request);

        assertEquals("Compass Longitude", response.modelo());
        assertFalse(response.disponivel());
        assertEquals(1, response.acessorios().size());
        assertEquals("GPS", response.acessorios().get(0).nome());
    }

    @Test
    void deveVincularAcessorioComSucesso() {
        Categoria categoria = new Categoria("Econômico", "Compactos", new BigDecimal("89.90"));
        categoria.setId(1L);

        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setPlaca("ABC1D23");
        veiculo.setModelo("Mobi");
        veiculo.setMarca("Fiat");
        veiculo.setAno(2023);
        veiculo.setCategoria(categoria);

        Acessorio wifi = new Acessorio("Wi-Fi", new BigDecimal("25.00"));
        wifi.setId(3L);

        when(repository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(acessorioService.buscarEntidade(3L)).thenReturn(wifi);

        VeiculoResponse response = service.vincularAcessorio(1L, 3L);

        assertEquals(1, response.acessorios().size());
        assertTrue(veiculo.getAcessorios().contains(wifi));
    }

    @Test
    void deveLancarExcecaoAoVincularAcessorioJaVinculado() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);

        Acessorio wifi = new Acessorio("Wi-Fi", new BigDecimal("25.00"));
        wifi.setId(3L);
        veiculo.adicionarAcessorio(wifi);

        when(repository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(acessorioService.buscarEntidade(3L)).thenReturn(wifi);

        assertThrows(RegraNegocioException.class, () -> service.vincularAcessorio(1L, 3L));
    }

    @Test
    void deveDesvincularAcessorioComSucesso() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);

        Acessorio wifi = new Acessorio("Wi-Fi", new BigDecimal("25.00"));
        wifi.setId(3L);
        veiculo.adicionarAcessorio(wifi);

        when(repository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(acessorioService.buscarEntidade(3L)).thenReturn(wifi);

        service.desvincularAcessorio(1L, 3L);

        assertFalse(veiculo.getAcessorios().contains(wifi));
    }
}
