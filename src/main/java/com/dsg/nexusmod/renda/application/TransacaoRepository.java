package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public interface TransacaoRepository {

	List<Transacao> buscar(String mesIso, TipoTransacao tipo, Long contaId);

	Optional<Transacao> findById(Long id);

	Transacao save(Transacao transacao);

	void deleteById(Long id);

	long countByConta(Long contaId);
}
