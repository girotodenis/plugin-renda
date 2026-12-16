package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Conta;

public interface ContaRepository {

	List<Conta> findAll();

	Optional<Conta> findById(Long id);

	Optional<Conta> findByNomeIgnoreCase(String nome);

	Conta save(Conta conta);

	void deleteById(Long id);
}
