package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.telemetry.Auditoria;
import com.dsg.nexusmod.telemetry.AuditoriaInput;
import com.dsg.nexusmod.telemetry.Telemetria;

public class ContaService implements ContaOperacoes {

	private final ContaRepository repository;
	private final TransacaoRepository transacaoRepository;
	private final InvestimentoRepository investimentoRepository;
	private final RendaTelemetria telemetria;

	public ContaService(ContaRepository repository, TransacaoRepository transacaoRepository,
			InvestimentoRepository investimentoRepository) {
		this(repository, transacaoRepository, investimentoRepository, RendaTelemetria.noop());
	}

	public ContaService(ContaRepository repository, TransacaoRepository transacaoRepository,
			InvestimentoRepository investimentoRepository, RendaTelemetria telemetria) {
		this.repository = repository;
		this.transacaoRepository = transacaoRepository;
		this.investimentoRepository = investimentoRepository;
		this.telemetria = telemetria == null ? RendaTelemetria.noop() : telemetria;
	}

	@Override
	public List<Conta> listar() {
		return repository.findAll();
	}

	@Override
	public Optional<Conta> buscar(Long id) {
		return repository.findById(id);
	}

	@Override
	@Telemetria(value = "conta", operacao = "salvar")
	@Auditoria(value = "salvarConta", categoria = RendaTelemetria.CATEGORIA)
	public Conta salvar(@AuditoriaInput Conta conta) {
		if (conta == null) {
			throw new RegraNegocioException("Dados da conta não informados");
		}
		String nome = conta.nome() == null ? "" : conta.nome().trim();
		if (nome.isEmpty()) {
			throw new RegraNegocioException("Informe o nome da instituição financeira");
		}
		BigDecimal saldoInicial = Moeda.normalizar(conta.saldoInicial());
		repository.findByNomeIgnoreCase(nome).ifPresent(existente -> {
			if (conta.id() == null || !existente.id().equals(conta.id())) {
				throw new RegraNegocioException("Já existe uma instituição chamada '" + nome + "'");
			}
		});
		Conta salva = repository.save(new Conta(conta.id(), nome, saldoInicial, conta.saldoAtual()));
		if (conta.id() == null) {
			telemetria.contaCriada();
		}
		return salva;
	}

	@Override
	@Telemetria(value = "conta", operacao = "excluir")
	@Auditoria(value = "excluirConta", categoria = RendaTelemetria.CATEGORIA)
	public void excluir(@AuditoriaInput Long id) {
		Conta conta = repository.findById(id)
				.orElseThrow(() -> new RegraNegocioException("Conta não encontrada"));
		long transacoes = transacaoRepository.countByConta(id);
		if (transacoes > 0) {
			throw new RegraNegocioException("Não é possível excluir '" + conta.nome() + "': existem "
					+ transacoes
					+ " transações vinculadas. Remova ou reatribua essas transações primeiro.");
		}
		long investimentos = investimentoRepository.countByConta(id);
		if (investimentos > 0) {
			throw new RegraNegocioException("Não é possível excluir '" + conta.nome() + "': existem "
					+ investimentos
					+ " investimentos vinculados. Remova esses investimentos primeiro.");
		}
		repository.deleteById(id);
		telemetria.contaExcluida();
	}
}
