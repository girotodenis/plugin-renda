package com.dsg.nexusmod.renda.domain;

public enum TipoTransacao {

	ENTRADA("Entrada"),
	SAIDA("Saída");

	private final String rotulo;

	TipoTransacao(String rotulo) {
		this.rotulo = rotulo;
	}

	public String rotulo() {
		return rotulo;
	}

	public boolean isEntrada() {
		return this == ENTRADA;
	}

	@Override
	public String toString() {
		return rotulo;
	}
}
