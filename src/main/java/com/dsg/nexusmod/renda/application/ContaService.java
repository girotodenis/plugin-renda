package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;

public class ContaService {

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

	public List<Conta> listar() {
		return repository.findAll();
	}

	public Optional<Conta> buscar(Long id) {
		return repository.findById(id);
	}

	public Conta salvar(Conta conta) {
		return telemetria.medir("conta", "salvar", () -> {
			boolean nova = conta == null || conta.id() == null;
			String acao = nova ? "CONTA_CRIAR" : "CONTA_ATUALIZAR";
			try {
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
				if (nova) {
					telemetria.contaCriada();
				}
				Map<String, Object> metadados = new LinkedHashMap<>();
				metadados.put("nome", salva.nome());
				metadados.put("saldoInicial", salva.saldoInicial());
				metadados.put("saldoAtual", salva.saldoAtual());
				telemetria.auditSucesso(acao, "conta", salva.id(),
						(nova ? "Conta criada: " : "Conta atualizada: ") + salva.nome(), metadados);
				return salva;
			} catch (RuntimeException e) {
				telemetria.auditFalha(acao, "conta", conta == null ? "" : conta.id(), "Falha ao salvar conta", e);
				throw e;
			}
		});
	}

	public void excluir(Long id) {
		telemetria.medirAcao("conta", "excluir", () -> {
			try {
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
				telemetria.auditSucesso("CONTA_EXCLUIR", "conta", id, "Conta excluída: " + conta.nome(),
						Map.of("nome", conta.nome()));
			} catch (RuntimeException e) {
				telemetria.auditFalha("CONTA_EXCLUIR", "conta", id, "Falha ao excluir conta", e);
				throw e;
			}
		});
	}
}
