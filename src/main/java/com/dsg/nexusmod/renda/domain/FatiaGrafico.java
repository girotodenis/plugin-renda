package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;

public record FatiaGrafico(String rotulo, BigDecimal valor) {

	public FatiaGrafico {
		valor = Moeda.normalizar(valor);
	}
}
