package com.gabrielf.controle_gastos.dto.response;

import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.model.Despesa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record DespesaResponse(

        UUID id,
        String descricao,
        BigDecimal valor,
        Categoria categoria,
        LocalDate data,
        String fornecedor
) {

    public static DespesaResponse from(Despesa despesa) {
        return new DespesaResponse(
                despesa.getId(),
                despesa.getDescricao(),
                despesa.getValor(),
                despesa.getCategoria(),
                despesa.getData(),
                despesa.getFornecedor()
        );
    }
}
