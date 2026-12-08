package com.gabrielf.controle_gastos.service;

import com.gabrielf.controle_gastos.dto.request.LoginRequest;
import com.gabrielf.controle_gastos.dto.response.TokenResponse;
import com.gabrielf.controle_gastos.exception.CredenciaisInvalidasException;
import com.gabrielf.controle_gastos.security.SecurityProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AuthServiceTest {

    private AuthService service;

    @BeforeEach
    void setUp() {
        var props = new SecurityProperties("admin", "senha-correta",
                "segredo-de-teste-com-mais-de-32-caracteres!!", 60);
        var key = new SecretKeySpec(props.jwtSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        service = new AuthService(props, new BCryptPasswordEncoder(),
                new NimbusJwtEncoder(new ImmutableSecret<>(key)));

    }

    @Test
    void deveGerarTokenComCredenciaisValidas() {
        TokenResponse resposta = service.login(new LoginRequest("admin", "senha-correta"));

        assertThat(resposta.token()).isNotBlank();
        assertThat(resposta.tipo()).isEqualTo("Bearer");
        assertThat(resposta.expiraEmSegundos()).isEqualTo(3600);

    }

    @Test
    void deveRecusarSenhaErrada() {
        assertThatThrownBy(() -> service.login(new LoginRequest("admin", "errada")))
                .isInstanceOf(CredenciaisInvalidasException.class);

    }

    @Test
    void deveRecusarUsuarioErrado() {
        assertThatThrownBy(() -> service.login(new LoginRequest("outro", "senha-correta")))
                .isInstanceOf(CredenciaisInvalidasException.class);

    }
}
