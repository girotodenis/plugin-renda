package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;
import java.time.YearMonth;

public record ResumoMensal(YearMonth mes, BigDecimal entradas, BigDecimal saidas) {

	public ResumoMensal {
		entradas = Moeda.normalizar(entradas);
		saidas = Moeda.normalizar(saidas);
	}
}
