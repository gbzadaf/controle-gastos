package com.gabrielf.controle_gastos.repository;

import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DespesaRepository extends JpaRepository<Despesa, UUID> {

    List<Despesa> findAllByOrderByDataDesc();

    List<Despesa> findByCategoriaOrderByDataDesc(Categoria categoria);

    //se a tabela estiver vazia, SUM retorna NULL, não zero. Sem o COALESCE, o endpoint /despesas/total devolveria null
    @Query("SELECT COALESCE(SUM(d.valor), 0) FROM Despesa d")
    BigDecimal somarTotal();

    @Query("""
            SELECT d.categoria AS categoria, SUM(d.valor) AS total
            FROM Despesa d
            GROUP BY d.categoria
            """)
    List<TotalPorCategoria> somarPorCategoria();

}
