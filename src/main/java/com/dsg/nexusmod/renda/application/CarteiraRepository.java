package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Carteira;

/**
 * Port de persistência de carteiras usado pela camada de aplicação do plugin.
 */
public interface CarteiraRepository {

	List<Carteira> findAll();

	Optional<Carteira> findById(Long id);

	Carteira save(Carteira carteira);

	void deleteById(Long id);
}
