package com.locadora.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.locadora.dto.ClienteRequest;
import com.locadora.dto.ClienteResponse;
import com.locadora.exception.GlobalExceptionHandler;
import com.locadora.exception.RecursoNaoEncontradoException;
import com.locadora.service.ClienteService;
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

@WebMvcTest(ClienteController.class)
@Import(GlobalExceptionHandler.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService service;

    @Test
    void deveListarClientesComStatus200() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new ClienteResponse(1L, "Ana Souza", "111.222.333-44", "ana@email.com", "85999999999", null, null)
        ));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"));
    }

    @Test
    void deveCriarClienteComStatus201() throws Exception {
        ClienteRequest req = new ClienteRequest("Ana Souza", "111.222.333-44", "ana@email.com", "85999999999");
        when(service.criar(any(ClienteRequest.class)))
                .thenReturn(new ClienteResponse(1L, "Ana Souza", "111.222.333-44", "ana@email.com", "85999999999", null, null));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpf").value("111.222.333-44"));
    }

    @Test
    void deveRetornar404QuandoClienteNaoExiste() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Cliente", 99L));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
