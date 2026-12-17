package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;

public class InvestimentoService {

	private final InvestimentoRepository repository;
	private final ContaRepository contaRepository;
	private final RendaTelemetria telemetria;

	public InvestimentoService(InvestimentoRepository repository, ContaRepository contaRepository) {
		this(repository, contaRepository, RendaTelemetria.noop());
	}

	public InvestimentoService(InvestimentoRepository repository, ContaRepository contaRepository,
			RendaTelemetria telemetria) {
		this.repository = repository;
		this.contaRepository = contaRepository;
		this.telemetria = telemetria == null ? RendaTelemetria.noop() : telemetria;
	}

	public List<Investimento> listar() {
		return repository.findAll();
	}

	public Investimento salvar(Investimento investimento) {
		return telemetria.medir("investimento", "salvar", () -> {
			boolean novo = investimento == null || investimento.id() == null;
			String acao = novo ? "INVESTIMENTO_CRIAR" : "INVESTIMENTO_ATUALIZAR";
			try {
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
				LocalDate atualizadoEm = investimento.atualizadoEm() == null ? LocalDate.now()
						: investimento.atualizadoEm();
				Investimento salvo = repository.save(new Investimento(investimento.id(), ativo,
						investimento.contaId(), investimento.contaNome(), valor, atualizadoEm));
				if (novo) {
					telemetria.investimentoCriado();
				}
				Map<String, Object> metadados = new LinkedHashMap<>();
				metadados.put("ativo", salvo.ativo());
				metadados.put("contaId", salvo.contaId());
				metadados.put("valorAtual", salvo.valorAtual());
				telemetria.auditSucesso(acao, "investimento", salvo.id(),
						(novo ? "Investimento criado: " : "Investimento atualizado: ") + salvo.ativo(),
						metadados);
				return salvo;
			} catch (RuntimeException e) {
				telemetria.auditFalha(acao, "investimento", investimento == null ? "" : investimento.id(),
						"Falha ao salvar investimento", e);
				throw e;
			}
		});
	}

	public Investimento atualizarValor(Long id, BigDecimal valorAtual) {
		return telemetria.medir("investimento", "atualizar_valor", () -> {
			try {
				if (id == null) {
					throw new RegraNegocioException("Investimento não informado");
				}
				BigDecimal valor = Moeda.normalizar(valorAtual);
				if (valor.signum() < 0) {
					throw new RegraNegocioException("O valor atual do investimento não pode ser negativo");
				}
				Investimento existente = repository.findById(id)
						.orElseThrow(() -> new RegraNegocioException("Investimento não encontrado"));
				Investimento atualizado = repository.atualizarValor(id, valor);
				Map<String, Object> metadados = new LinkedHashMap<>();
				metadados.put("ativo", existente.ativo());
				metadados.put("valorAnterior", existente.valorAtual());
				metadados.put("valorAtual", valor);
				telemetria.auditSucesso("INVESTIMENTO_ATUALIZAR_VALOR", "investimento", id,
						"Valor do investimento atualizado: " + existente.ativo(), metadados);
				return atualizado;
			} catch (RuntimeException e) {
				telemetria.auditFalha("INVESTIMENTO_ATUALIZAR_VALOR", "investimento", id,
						"Falha ao atualizar valor do investimento", e);
				throw e;
			}
		});
	}

	public void excluir(Long id) {
		telemetria.medirAcao("investimento", "excluir", () -> {
			try {
				if (id == null) {
					return;
				}
				Optional<Investimento> existente = repository.findById(id);
				repository.deleteById(id);
				telemetria.investimentoExcluido();
				Map<String, Object> metadados = new LinkedHashMap<>();
				existente.ifPresent(i -> {
					metadados.put("ativo", i.ativo());
					metadados.put("contaId", i.contaId());
					metadados.put("valorAtual", i.valorAtual());
				});
				telemetria.auditSucesso("INVESTIMENTO_EXCLUIR", "investimento", id, "Investimento excluído",
						metadados);
			} catch (RuntimeException e) {
				telemetria.auditFalha("INVESTIMENTO_EXCLUIR", "investimento", id,
						"Falha ao excluir investimento", e);
				throw e;
			}
		});
	}

	public List<FatiaGrafico> distribuicaoPorInstituicao() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::contaNome);
	}

	public List<FatiaGrafico> distribuicaoPorAtivo() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::ativo);
	}
}
