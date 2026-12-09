package com.locadora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locadora.dto.AcessorioRequest;
import com.locadora.dto.AcessorioResponse;
import com.locadora.exception.GlobalExceptionHandler;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.service.AcessorioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AcessorioController.class)
@Import(GlobalExceptionHandler.class)
class AcessorioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AcessorioService service;

    @Test
    void deveListarAcessoriosComStatus200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new AcessorioResponse(1L, "GPS", new BigDecimal("15.00"))
        ));

        mockMvc.perform(get("/acessorios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("GPS"));
    }

    @Test
    void deveCriarAcessorioComStatus201() throws Exception {
        AcessorioRequest req = new AcessorioRequest("GPS", new BigDecimal("15.00"));
        when(service.criar(any(AcessorioRequest.class)))
                .thenReturn(new AcessorioResponse(1L, "GPS", new BigDecimal("15.00")));

        mockMvc.perform(post("/acessorios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveRetornar404QuandoAcessorioNaoEncontrado() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Acessório", 99L));

        mockMvc.perform(get("/acessorios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
