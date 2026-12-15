package com.gabrielf.controle_gastos.controller;

import com.gabrielf.controle_gastos.dto.response.TokenResponse;
import com.gabrielf.controle_gastos.exception.CredenciaisInvalidasException;
import com.gabrielf.controle_gastos.security.SecurityConfig;
import com.gabrielf.controle_gastos.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
public class AuthControllerTest {

    private static final String LOGIN_URL = "/api/v1/auth/login";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService service;

    @Test
    void deveRetornarTokenQuandoCredenciaisValidas() throws Exception {
        when(service.login(any())).thenReturn(new TokenResponse("abc.def.ghi", "Bearer", 3600));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"admin","senha":"dev123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("abc.def.ghi"))
                .andExpect(jsonPath("$.tipo").value("Bearer"));

    }

    @Test
    void deveRetornar401QuandoCredenciaisInvalidas() throws Exception {
        when(service.login(any())).thenThrow(new CredenciaisInvalidasException());

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"admin","senha":"errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Usuário ou senha inválidos"));

    }

    @Test
    void deveRetornar400QuandoCamposVazios() throws Exception {
        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario":"","senha":""}
                                """))
                .andExpect(status().isBadRequest());

    }
}
