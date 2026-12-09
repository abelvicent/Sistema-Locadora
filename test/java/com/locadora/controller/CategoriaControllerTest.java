package com.locadora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locadora.dto.CategoriaRequest;
import com.locadora.dto.CategoriaResponse;
import com.locadora.exception.GlobalExceptionHandler;
import com.locadora.exception.RegraNegocioException;
import com.locadora.service.CategoriaService;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriaController.class)
@Import(GlobalExceptionHandler.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoriaService service;

    @Test
    void deveListarCategoriasComStatus200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new CategoriaResponse(1L, "SUV", "Utilitários", new BigDecimal("189.90"), 2)
        ));

        mockMvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("SUV"));
    }

    @Test
    void deveCriarCategoriaComStatus201() throws Exception {
        CategoriaRequest req = new CategoriaRequest("SUV", "Utilitários", new BigDecimal("189.90"));
        when(service.criar(any(CategoriaRequest.class)))
                .thenReturn(new CategoriaResponse(1L, "SUV", "Utilitários", new BigDecimal("189.90"), 0));

        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveRetornar400QuandoExcluirCategoriaComVeiculos() throws Exception {
        doThrow(new RegraNegocioException("Categoria possui veículos vinculados"))
                .when(service).excluir(1L);

        mockMvc.perform(delete("/categorias/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
