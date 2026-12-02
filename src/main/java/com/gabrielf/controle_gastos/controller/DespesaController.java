package com.gabrielf.controle_gastos.controller;

import com.gabrielf.controle_gastos.dto.request.DespesaRequest;
import com.gabrielf.controle_gastos.dto.response.DespesaResponse;
import com.gabrielf.controle_gastos.dto.response.TotalResponse;
import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.service.DespesaService;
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

@RestController
@RequestMapping("/api/v1/despesas")
@RequiredArgsConstructor
public class DespesaController {

    private final DespesaService service;

    @PostMapping
    public ResponseEntity<DespesaResponse> criar (@Valid @RequestBody DespesaRequest request){

        DespesaResponse criada = service.criar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada);

    }

    @GetMapping
    public List<DespesaResponse> listar(@RequestParam(required = false) Categoria categoria) {
        return service.listar(categoria);

    }

    @GetMapping("/{id}")
    public DespesaResponse buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(id);

    }

    @GetMapping("/total")
    public TotalResponse total() {
        return service.total();

    }

    @GetMapping("/total-por-categoria")
    public Map<Categoria, BigDecimal> totalPorCategoria() {
        return service.totalPorCategoria();

    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);

    }


}
