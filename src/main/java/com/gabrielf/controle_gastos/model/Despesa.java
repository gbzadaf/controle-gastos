package com.gabrielf.controle_gastos.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "despesas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Despesa {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    @Column(nullable = false)
    private LocalDate data;

    @Column(length = 100)
    private String fornecedor;

    @Builder
    public Despesa(String descricao, BigDecimal valor, Categoria categoria,
                   LocalDate data, String fornecedor) {
        this.descricao = descricao;
        this.valor = valor;
        this.categoria = categoria;
        this.data = data;
        this.fornecedor = fornecedor;

    }
}
