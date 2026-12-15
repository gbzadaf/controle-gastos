package com.gabrielf.controle_gastos.controller;

import com.gabrielf.controle_gastos.dto.response.DespesaResponse;
import com.gabrielf.controle_gastos.exception.DespesaNaoEncontradaException;
import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.security.SecurityConfig;
import com.gabrielf.controle_gastos.service.DespesaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DespesaController.class)
@Import(SecurityConfig.class)
public class DespesaControllerTest {

    private static final String BASE_URL = "/api/v1/despesas";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DespesaService service;

    @Test
    void deveCriarDespesaERetornar201() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.criar(any())).thenReturn(new DespesaResponse(
                id, "Farinha", new BigDecimal("100.00"),
                Categoria.MERCADORIAS, LocalDate.of(2026, 1, 10), null));

        mockMvc.perform(post(BASE_URL)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "descricao": "Farinha",
                                  "valor": 100.00,
                                  "categoria": "MERCADORIAS",
                                  "data": "2026-01-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.descricao").value("Farinha"));

    }

    @Test
    void deveRetornar400QuandoDadosInvalidos() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "descricao": "",
                                  "valor": -5,
                                  "categoria": "MERCADORIAS",
                                  "data": "2026-01-10"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes.length()").value(2));

    }

    @Test
    void deveRetornar400QuandoCategoriaInvalida() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "descricao": "Farinha",
                                  "valor": 100,
                                  "categoria": "XYZ",
                                  "data": "2026-01-10"
                                }
                                """))
                .andExpect(status().isBadRequest());

    }

    @Test
    void deveRetornar404AoExcluirDespesaInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new DespesaNaoEncontradaException(id)).when(service).excluir(id);

        mockMvc.perform(delete(BASE_URL + "/{id}", id).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

    }

    @Test
    void deveRetornar400QuandoIdNaoForUuid() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/{id}", "abc").with(jwt()))
                .andExpect(status().isBadRequest());

    }

    @Test
    void deveRetornar204AoExcluir() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/{id}", UUID.randomUUID()).with(jwt()))
                .andExpect(status().isNoContent());

    }

    @Test
    void deveRetornar200AoBuscarPorId() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.buscarPorId(id)).thenReturn(new DespesaResponse(
                id, "Farinha", new BigDecimal("100.00"),
                Categoria.MERCADORIAS, LocalDate.of(2026, 1, 10), null));

        mockMvc.perform(get(BASE_URL + "/{id}", id).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));

    }

    @Test
    void deveRetornar404AoBuscarIdInexistente() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.buscarPorId(id)).thenThrow(new DespesaNaoEncontradaException(id));

        mockMvc.perform(get(BASE_URL + "/{id}", id).with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isUnauthorized());

    }

}
