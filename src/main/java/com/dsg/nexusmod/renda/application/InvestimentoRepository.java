package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Investimento;

public interface InvestimentoRepository {

	List<Investimento> findAll();

	Optional<Investimento> findById(Long id);

	Investimento save(Investimento investimento);

	Investimento atualizarValor(Long id, java.math.BigDecimal valorAtual);

	void deleteById(Long id);

	long countByConta(Long contaId);
}
