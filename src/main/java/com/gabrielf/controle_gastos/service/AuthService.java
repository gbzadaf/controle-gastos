package com.gabrielf.controle_gastos.service;

import com.gabrielf.controle_gastos.dto.request.LoginRequest;
import com.gabrielf.controle_gastos.dto.response.TokenResponse;
import com.gabrielf.controle_gastos.exception.CredenciaisInvalidasException;
import com.gabrielf.controle_gastos.security.SecurityProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;


@Service
public class AuthService {

    private final SecurityProperties props;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final String senhaHash;

    public AuthService(SecurityProperties props, PasswordEncoder encoder, JwtEncoder jwtEncoder) {
        this.props = props;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.senhaHash = encoder.encode(props.password());

    }

    public TokenResponse login(LoginRequest request) {

        boolean usuarioOk = props.username().equals(request.usuario());
        boolean senhaOk = encoder.matches(request.senha(), senhaHash);

        if (!usuarioOk || !senhaOk) {
            throw new CredenciaisInvalidasException();
        }

        Instant agora =  Instant.now();
        Duration validade = Duration.ofMinutes(props.jwtExpirationMinutes());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(props.username())
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(token, "Bearer", validade.toSeconds());

    }

}
