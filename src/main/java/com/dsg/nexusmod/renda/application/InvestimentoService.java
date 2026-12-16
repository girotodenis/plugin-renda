package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;

public class InvestimentoService {

	private final InvestimentoRepository repository;
	private final ContaRepository contaRepository;

	public InvestimentoService(InvestimentoRepository repository, ContaRepository contaRepository) {
		this.repository = repository;
		this.contaRepository = contaRepository;
	}

	public List<Investimento> listar() {
		return repository.findAll();
	}

	public Investimento salvar(Investimento investimento) {
		if (investimento == null) {
			throw new RegraNegocioException("Dados do investimento não informados");
		}
		String ativo = investimento.ativo() == null ? "" : investimento.ativo().trim();
		if (ativo.isEmpty()) {
			throw new RegraNegocioException("Informe o ativo ou produto");
		}
		if (investimento.contaId() == null) {
			throw new RegraNegocioException("Selecione a instituição do investimento");
		}
		if (contaRepository.findById(investimento.contaId()).isEmpty()) {
			throw new RegraNegocioException("Instituição selecionada não encontrada");
		}
		BigDecimal valor = Moeda.normalizar(investimento.valorAtual());
		if (valor.signum() < 0) {
			throw new RegraNegocioException("O valor atual do investimento não pode ser negativo");
		}
		LocalDate atualizadoEm = investimento.atualizadoEm() == null ? LocalDate.now() : investimento.atualizadoEm();
		return repository.save(new Investimento(investimento.id(), ativo, investimento.contaId(),
				investimento.contaNome(), valor, atualizadoEm));
	}

	public Investimento atualizarValor(Long id, BigDecimal valorAtual) {
		if (id == null) {
			throw new RegraNegocioException("Investimento não informado");
		}
		BigDecimal valor = Moeda.normalizar(valorAtual);
		if (valor.signum() < 0) {
			throw new RegraNegocioException("O valor atual do investimento não pode ser negativo");
		}
		repository.findById(id).orElseThrow(() -> new RegraNegocioException("Investimento não encontrado"));
		return repository.atualizarValor(id, valor);
	}

	public void excluir(Long id) {
		if (id != null) {
			repository.deleteById(id);
		}
	}

	public List<FatiaGrafico> distribuicaoPorInstituicao() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::contaNome);
	}

	public List<FatiaGrafico> distribuicaoPorAtivo() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::ativo);
	}
}
