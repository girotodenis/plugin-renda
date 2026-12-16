package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Investimento(Long id, String ativo, Long contaId, String contaNome, BigDecimal valorAtual,
		LocalDate atualizadoEm) {

	public Investimento {
		valorAtual = Moeda.normalizar(valorAtual);
		atualizadoEm = atualizadoEm == null ? LocalDate.now() : atualizadoEm;
	}
}
