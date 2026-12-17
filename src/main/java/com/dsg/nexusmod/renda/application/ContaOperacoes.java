package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Conta;

/**
 * Contrato instrumentado das operações de contas.
 */
public interface ContaOperacoes {

	List<Conta> listar();

	Optional<Conta> buscar(Long id);

	Conta salvar(Conta conta);

	void excluir(Long id);
}
