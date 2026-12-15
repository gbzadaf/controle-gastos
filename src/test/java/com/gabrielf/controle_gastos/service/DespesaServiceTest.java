package com.gabrielf.controle_gastos.service;

import com.gabrielf.controle_gastos.dto.request.DespesaRequest;
import com.gabrielf.controle_gastos.dto.response.DespesaResponse;
import com.gabrielf.controle_gastos.exception.DespesaNaoEncontradaException;
import com.gabrielf.controle_gastos.model.Categoria;
import com.gabrielf.controle_gastos.model.Despesa;
import com.gabrielf.controle_gastos.repository.DespesaRepository;
import com.gabrielf.controle_gastos.repository.TotalPorCategoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DespesaServiceTest {

    @Mock
    private DespesaRepository  despesaRepository;

    @InjectMocks
    private DespesaService  despesaService;

    @Test
    void deveCriarDespesaRemovendoEspacosDaDescricao() {

        when(despesaRepository.save(any(Despesa.class))).thenAnswer(i -> i.getArgument(0));
        var request = new DespesaRequest("  Farinha  ", new BigDecimal("100.00"),
                Categoria.MERCADORIAS, LocalDate.now(), null);

        DespesaResponse response = despesaService.criar(request);

        assertThat(response.descricao()).isEqualTo("Farinha");
        assertThat(response.categoria()).isEqualTo(Categoria.MERCADORIAS);

    }

    @Test
    void deveLancarExcecaoAoExcluirDespesaInexistente() {

        UUID id = UUID.randomUUID();
        when(despesaRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> despesaService.excluir(id))
                .isInstanceOf(DespesaNaoEncontradaException.class);

        verify(despesaRepository, never()).deleteById(any());

    }

    @Test
    void deveExcluirDespesaExistente() {
        UUID id = UUID.randomUUID();
        when(despesaRepository.existsById(id)).thenReturn(true);

        despesaService.excluir(id);

        verify(despesaRepository).deleteById(id);

    }

    @Test
    void deveRetornarTodasAsCategoriasMesmoSemDespesas() {
        TotalPorCategoria contas = mock(TotalPorCategoria.class);
        when(contas.getCategoria()).thenReturn(Categoria.CONTAS);
        when(contas.getTotal()).thenReturn(new BigDecimal("800.00"));
        when(despesaRepository.somarPorCategoria()).thenReturn(List.of(contas));

        Map<Categoria, BigDecimal> totais = despesaService.totalPorCategoria();

        assertThat(totais).hasSize(3);
        assertThat(totais.get(Categoria.CONTAS)).isEqualByComparingTo("800.00");
        assertThat(totais.get(Categoria.IMPREVISTOS)).isEqualByComparingTo("0");

    }

    @Test
    void deveListarTodasQuandoCategoriaNaoInformada() {
        when(despesaRepository.findAllByOrderByDataDesc()).thenReturn(List.of());

        despesaService.listar(null);

        verify(despesaRepository).findAllByOrderByDataDesc();
        verify(despesaRepository, never()).findByCategoriaOrderByDataDesc(any());

    }

    @Test
    void deveBuscarDespesaPorId() {
        UUID id = UUID.randomUUID();
        Despesa despesa = Despesa.builder()
                .descricao("Farinha")
                .valor(new BigDecimal("100.00"))
                .categoria(Categoria.MERCADORIAS)
                .data(LocalDate.now())
                .build();
        when(despesaRepository.findById(id)).thenReturn(Optional.of(despesa));

        DespesaResponse response = despesaService.buscarPorId(id);

        assertThat(response.descricao()).isEqualTo("Farinha");
    }

    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        UUID id = UUID.randomUUID();
        when(despesaRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> despesaService.buscarPorId(id))
                .isInstanceOf(DespesaNaoEncontradaException.class);
    }

}
