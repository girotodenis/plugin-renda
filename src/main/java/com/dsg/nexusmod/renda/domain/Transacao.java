package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transacao(Long id, TipoTransacao tipo, BigDecimal valor, LocalDate data, String descricao,
		String categoria, Long contaId, String contaNome) {

	public Transacao {
		valor = Moeda.normalizar(valor);
		descricao = descricao == null ? "" : descricao;
		categoria = categoria == null || categoria.isBlank() ? "Sem categoria" : categoria.trim();
	}

	public BigDecimal valorComSinal() {
		return tipo == TipoTransacao.ENTRADA ? valor : valor.negate();
	}
}
