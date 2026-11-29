package com.gabrielf.controle_gastos.repository;

import com.gabrielf.controle_gastos.model.Categoria;

import java.math.BigDecimal;

public interface TotalPorCategoria {

    Categoria getCategoria();
    BigDecimal getTotal();
}
