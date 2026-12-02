package com.gabrielf.controle_gastos.service;

import com.gabrielf.controle_gastos.dto.request.DespesaRequest;
import com.gabrielf.controle_gastos.dto.response.DespesaResponse;
import com.gabrielf.controle_gastos.dto.response.TotalResponse;
import com.gabrielf.controle_gastos.exception.DespesaNaoEncontradaException;
import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.model.Despesa;
import com.gabrielf.controle_gastos.repository.DespesaRepository;
import com.gabrielf.controle_gastos.repository.TotalPorCategoria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DespesaService {

    private final DespesaRepository despesaRepository;

    @Transactional
    public DespesaResponse criar(DespesaRequest request) {

        Despesa despesa = Despesa.builder()
                .descricao(request.descricao().trim())
                .valor(request.valor())
                .categoria(request.categoria())
                .data(request.data())
                .fornecedor(request.fornecedor())
                .build();

        Despesa salva = despesaRepository.save(despesa);
        log.info("Despesa criada: id={}, categoria={}", salva.getId(), salva.getCategoria());
        return DespesaResponse.from(salva);

    }

    public List<DespesaResponse> listar(Categoria categoria) {
        List<Despesa> despesas = (categoria == null)
                ? despesaRepository.findAllByOrderByDataDesc()
                : despesaRepository.findByCategoriaOrderByDataDesc(categoria);

        return despesas.stream().map(DespesaResponse::from).toList();

    }

    public DespesaResponse buscarPorId(UUID id) {
        return despesaRepository.findById(id)
                .map(DespesaResponse::from)
                .orElseThrow(() -> new DespesaNaoEncontradaException(id));

    }

    @Transactional
    public void excluir(UUID id) {
        if (!despesaRepository.existsById(id)) {
            throw new DespesaNaoEncontradaException(id);
        }

        despesaRepository.deleteById(id);
        log.info("Despesa excluída: id={}", id);

    }

    public TotalResponse total() {
        return new TotalResponse(despesaRepository.somarTotal());

    }

    /*
    o GROUP BY só devolve categorias que têm despesas. Se a padaria não teve imprevistos, a chave IMPREVISTOS
    simplesmente sumiria do JSON, e o frontend teria de tratar a ausência. Preenchendo tudo com zero primeiro,
    a resposta sempre tem as 3 categorias.
     */
    public Map<Categoria, BigDecimal> totalPorCategoria() {
        Map<Categoria, BigDecimal> resultado = new EnumMap<>(Categoria.class);
        for (Categoria c : Categoria.values()) {
            resultado.put(c, BigDecimal.ZERO);
        }
        for (TotalPorCategoria t : despesaRepository.somarPorCategoria()) {
            resultado.put(t.getCategoria(), t.getTotal());
        }
        return resultado;

    }

}
