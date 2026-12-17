package com.dsg.nexusmod.renda.application;

import java.time.YearMonth;
import java.util.List;

import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

/**
 * Contrato instrumentado das operações de transações.
 */
public interface TransacaoOperacoes {

	List<Transacao> listar(YearMonth mes, TipoTransacao tipo, Long contaId);

	List<Transacao> listarTodas();

	Transacao salvar(Transacao transacao);

	void excluir(Long id);
}
