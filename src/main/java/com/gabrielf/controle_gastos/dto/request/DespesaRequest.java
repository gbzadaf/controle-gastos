package com.gabrielf.controle_gastos.dto.request;

import com.gabrielf.controle_gastos.model.Categoria;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DespesaRequest(

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        String descricao,

        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais")
        BigDecimal valor,

        @NotNull(message = "A categoria é obrigatória")
        Categoria categoria,

        @NotNull(message = "A data é obrigatória")
        @PastOrPresent(message = "A data não pode ser futura")
        LocalDate data,

        @Size(max = 100, message = "O fornecedor deve ter no máximo 100 caracteres")
        String fornecedor

) {
}
