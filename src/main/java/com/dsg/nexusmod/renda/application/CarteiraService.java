package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.di.Service;
import com.dsg.nexusmod.renda.domain.Carteira;

/**
 * Use-case de carteiras: lista, salva e remove usando o port
 * {@link CarteiraRepository}.
 */
@Service
public class CarteiraService {

	private final CarteiraRepository repository;

	@Inject
	public CarteiraService(CarteiraRepository repository) {
		this.repository = repository;
	}

	public List<Carteira> listar() {
		return repository.findAll();
	}

	public Optional<Carteira> buscar(Long id) {
		return repository.findById(id);
	}

	public Carteira salvar(Carteira carteira) {
		return repository.save(carteira);
	}

	public void remover(Long id) {
		repository.deleteById(id);
	}
}
