package com.gabrielf.controle_gastos.controller;

import com.gabrielf.controle_gastos.dto.request.LoginRequest;
import com.gabrielf.controle_gastos.dto.response.TokenResponse;
import com.gabrielf.controle_gastos.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticação", description = "Login do dono da padaria")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @Operation(summary = "Login",
            description = "Troca usuário e senha por um token JWT. "
                    + "Use o token no botão **Authorize** para chamar os outros endpoints.")
    @SecurityRequirements  // vazio = este endpoint não exige token
    @ApiResponse(responseCode = "200", description = "Token emitido")
    @ApiResponse(responseCode = "400", description = "Usuário ou senha em branco")
    @ApiResponse(responseCode = "401", description = "Usuário ou senha inválidos")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);

    }
}
