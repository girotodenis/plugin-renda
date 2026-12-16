package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;

public record Conta(Long id, String nome, BigDecimal saldoInicial, BigDecimal saldoAtual) {

	public Conta {
		saldoInicial = Moeda.normalizar(saldoInicial);
		saldoAtual = saldoAtual == null ? saldoInicial : Moeda.normalizar(saldoAtual);
	}
}
