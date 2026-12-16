package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;

final class Distribuicao {

	private Distribuicao() {
	}

	static List<FatiaGrafico> agrupar(List<Investimento> investimentos, Function<Investimento, String> chave) {
		Map<String, BigDecimal> totais = new LinkedHashMap<>();
		for (Investimento investimento : investimentos) {
			if (investimento.valorAtual().signum() <= 0) {
				continue;
			}
			String rotulo = chave.apply(investimento);
			if (rotulo == null || rotulo.isBlank()) {
				rotulo = "Sem nome";
			}
			totais.merge(rotulo, investimento.valorAtual(), BigDecimal::add);
		}
		return totais.entrySet().stream()
				.sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
						.thenComparing(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER)))
				.map(entrada -> new FatiaGrafico(entrada.getKey(), Moeda.normalizar(entrada.getValue())))
				.toList();
	}
}
