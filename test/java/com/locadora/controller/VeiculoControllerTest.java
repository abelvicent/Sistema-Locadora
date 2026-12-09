package com.locadora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locadora.dto.VeiculoRequest;
import com.locadora.dto.VeiculoResponse;
import com.locadora.exception.GlobalExceptionHandler;
import com.locadora.service.VeiculoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VeiculoController.class)
@Import(GlobalExceptionHandler.class)
class VeiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VeiculoService service;

    @Test
    void deveListarVeiculosComStatus200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new VeiculoResponse(1L, "ABC1D23", "Compass", "Jeep", 2024, "Preto", true, 1L, "SUV", List.of())
        ));

        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].placa").value("ABC1D23"));
    }

    @Test
    void deveCriarVeiculoComStatus201() throws Exception {
        VeiculoRequest req = new VeiculoRequest("ABC1D23", "Compass", "Jeep", 2024, "Preto", true, 1L, null);
        when(service.criar(any(VeiculoRequest.class)))
                .thenReturn(new VeiculoResponse(1L, "ABC1D23", "Compass", "Jeep", 2024, "Preto", true, 1L, "SUV", List.of()));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modelo").value("Compass"));
    }

    @Test
    void deveVincularAcessorioComStatus200() throws Exception {
        when(service.vincularAcessorio(1L, 2L))
                .thenReturn(new VeiculoResponse(1L, "ABC1D23", "Compass", "Jeep", 2024, "Preto", true, 1L, "SUV", List.of()));

        mockMvc.perform(post("/veiculos/1/acessorios/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }
}
