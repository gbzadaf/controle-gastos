package com.gabrielf.controle_gastos.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthFluxoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void tokenEmitidoNoLoginDeveSerAceitoNasRotasProtegidas() throws Exception {
        String corpo = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"admin\",\"senha\":\"dev123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(corpo, "$.token");

        mockMvc.perform(get("/api/v1/despesas"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/despesas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/despesas").header("Authorization", "Bearer token.invalido.aqui"))
                .andExpect(status().isUnauthorized());

    }

    @Test
    void documentacaoDeveSerPublicaMasEndpointsContinuamProtegidos() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/despesas"))
                .andExpect(status().isUnauthorized());

    }
}
