package com.gabrielf.controle_gastos.repository;

import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.model.Despesa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class DespesaRepositoryTest {

    @Autowired
    private DespesaRepository repository;

    private Despesa criar(String descricao, String valor, Categoria categoria, LocalDate data) {
        return repository.save(Despesa.builder()
                .descricao(descricao)
                .valor(new BigDecimal(valor))
                .categoria(categoria)
                .data(data)
                .build());
    }

    @Test
    void deveRetornarZeroQuandoNaoHaDespesas() {
        assertThat(repository.somarTotal()).isEqualByComparingTo("0");
    }

    @Test
    void deveSomarTotalGeral() {
        criar("Farinha", "100.50", Categoria.MERCADORIAS, LocalDate.now());
        criar("Luz", "200.00", Categoria.CONTAS, LocalDate.now());

        assertThat(repository.somarTotal()).isEqualByComparingTo("300.50");
    }

    @Test
    void deveSomarPorCategoria() {
        criar("Farinha", "100.00", Categoria.MERCADORIAS, LocalDate.now());
        criar("Manteiga", "50.00", Categoria.MERCADORIAS, LocalDate.now());
        criar("Forno quebrado", "400.00", Categoria.IMPREVISTOS, LocalDate.now());

        List<TotalPorCategoria> totais = repository.somarPorCategoria();

        assertThat(totais).hasSize(2);
        assertThat(totais)
                .filteredOn(t -> t.getCategoria() == Categoria.MERCADORIAS)
                .singleElement()
                .satisfies(t -> assertThat(t.getTotal()).isEqualByComparingTo("150.00"));
    }

    @Test
    void deveFiltrarPorCategoriaOrdenandoPorDataDecrescente() {
        criar("Luz", "200.00", Categoria.CONTAS, LocalDate.of(2026, 1, 10));
        criar("Água", "80.00", Categoria.CONTAS, LocalDate.of(2026, 2, 10));
        criar("Farinha", "100.00", Categoria.MERCADORIAS, LocalDate.of(2026, 3, 10));

        List<Despesa> contas = repository.findByCategoriaOrderByDataDesc(Categoria.CONTAS);

        assertThat(contas).extracting(Despesa::getDescricao).containsExactly("Água", "Luz");
    }


}
