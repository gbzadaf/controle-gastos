package com.gabrielf.controle_gastos.controller;

import com.gabrielf.controle_gastos.dto.request.DespesaRequest;
import com.gabrielf.controle_gastos.dto.response.DespesaResponse;
import com.gabrielf.controle_gastos.dto.response.TotalResponse;
import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.service.DespesaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Despesas", description = "Controle de gastos da padaria")
@RestController
@RequestMapping("/api/v1/despesas")
@RequiredArgsConstructor
public class DespesaController {

    private final DespesaService service;

    @Operation(summary = "Cadastrar despesa",
            description = "Registra uma nova despesa. A data não pode ser futura.")
    @ApiResponse(responseCode = "201", description = "Despesa criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Token ausente ou inválido")
    @PostMapping
    public ResponseEntity<DespesaResponse> criar (@Valid @RequestBody DespesaRequest request){

        DespesaResponse criada = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada);

    }

    @Operation(summary = "Listar despesas",
            description = "Lista todas as despesas, da mais recente para a mais antiga. "
                    + "Use o parâmetro `categoria` para filtrar.")
    @ApiResponse(responseCode = "200", description = "Lista de despesas (vazia se não houver nenhuma)")
    @ApiResponse(responseCode = "400", description = "Categoria inválida")
    @GetMapping
    public List<DespesaResponse> listar(@RequestParam(required = false) Categoria categoria) {
        return service.listar(categoria);

    }

    @Operation(summary = "Buscar despesa por id")
    @ApiResponse(responseCode = "200", description = "Despesa encontrada")
    @ApiResponse(responseCode = "400", description = "Id não é um UUID válido")
    @ApiResponse(responseCode = "404", description = "Despesa não encontrada")
    @GetMapping("/{id}")
    public DespesaResponse buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(id);

    }

    @Operation(summary = "Total gasto",
            description = "Soma de todas as despesas. Retorna 0 quando não há despesas.")
    @ApiResponse(responseCode = "200", description = "Total geral")
    @GetMapping("/total")
    public TotalResponse total() {
        return service.total();

    }

    @Operation(summary = "Total por categoria",
            description = "Soma por categoria. Sempre retorna as 3 categorias, "
                    + "com 0 para as que não têm despesas.")
    @ApiResponse(responseCode = "200", description = "Totais por categoria")
    @GetMapping("/total-por-categoria")
    public Map<Categoria, BigDecimal> totalPorCategoria() {
        return service.totalPorCategoria();

    }

    @Operation(summary = "Excluir despesa")
    @ApiResponse(responseCode = "204", description = "Excluída")
    @ApiResponse(responseCode = "404", description = "Despesa não encontrada")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);

    }


}
