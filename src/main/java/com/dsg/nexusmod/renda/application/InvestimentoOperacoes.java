package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.util.List;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;

/**
 * Contrato instrumentado das operações de investimentos.
 */
public interface InvestimentoOperacoes {

	List<Investimento> listar();

	Investimento salvar(Investimento investimento);

	Investimento atualizarValor(Long id, BigDecimal valorAtual);

	void excluir(Long id);

	List<FatiaGrafico> distribuicaoPorInstituicao();

	List<FatiaGrafico> distribuicaoPorAtivo();
}
