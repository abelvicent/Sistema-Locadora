package com.locadora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locadora.dto.CnhRequest;
import com.locadora.dto.CnhResponse;
import com.locadora.exception.GlobalExceptionHandler;
import com.locadora.exception.RegraNegocioException;
import com.locadora.service.CnhService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CnhController.class)
@Import(GlobalExceptionHandler.class)
class CnhControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CnhService service;

    @Test
    void deveListarCnhsComStatus200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new CnhResponse(1L, "12345678901", "AB", LocalDate.of(2029, 12, 31), 1L, "Ana Souza")
        ));

        mockMvc.perform(get("/cnhs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("AB"));
    }

    @Test
    void deveCriarCnhComStatus201() throws Exception {
        CnhRequest req = new CnhRequest("12345678901", "AB", LocalDate.of(2029, 12, 31), 1L);
        when(service.criar(any(CnhRequest.class)))
                .thenReturn(new CnhResponse(1L, "12345678901", "AB", LocalDate.of(2029, 12, 31), 1L, "Ana Souza"));

        mockMvc.perform(post("/cnhs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value("12345678901"));
    }

    @Test
    void deveRetornar400QuandoClienteJaPossuiCnh() throws Exception {
        CnhRequest req = new CnhRequest("12345678901", "AB", LocalDate.of(2029, 12, 31), 1L);
        when(service.criar(any(CnhRequest.class)))
                .thenThrow(new RegraNegocioException("Cliente já possui CNH cadastrada"));

        mockMvc.perform(post("/cnhs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
