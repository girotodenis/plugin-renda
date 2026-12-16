package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record ResumoFinanceiro(BigDecimal saldoContas, BigDecimal totalInvestido, BigDecimal patrimonioTotal,
		BigDecimal entradasMes, BigDecimal saidasMes, YearMonth mesReferencia,
		List<FatiaGrafico> investimentosPorInstituicao, List<FatiaGrafico> investimentosPorAtivo,
		List<ResumoMensal> historicoMensal) {

	public BigDecimal saldoMes() {
		return entradasMes.subtract(saidasMes);
	}
}
