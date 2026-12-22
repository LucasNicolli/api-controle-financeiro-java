package br.com.lucasnicolli.financeiro.dto;

import java.math.BigDecimal;

public record ResumoMensalResponse(
        int ano,
        int mes,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo
) {
}
