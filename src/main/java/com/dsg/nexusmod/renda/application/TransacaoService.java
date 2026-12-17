package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class TransacaoService {

	private final TransacaoRepository repository;
	private final ContaRepository contaRepository;
	private final RendaTelemetria telemetria;

	public TransacaoService(TransacaoRepository repository, ContaRepository contaRepository) {
		this(repository, contaRepository, RendaTelemetria.noop());
	}

	public TransacaoService(TransacaoRepository repository, ContaRepository contaRepository,
			RendaTelemetria telemetria) {
		this.repository = repository;
		this.contaRepository = contaRepository;
		this.telemetria = telemetria == null ? RendaTelemetria.noop() : telemetria;
	}

	public List<Transacao> listar(YearMonth mes, TipoTransacao tipo, Long contaId) {
		return repository.buscar(mes == null ? null : mes.toString(), tipo, contaId);
	}

	public List<Transacao> listarTodas() {
		return repository.buscar(null, null, null);
	}

	public Transacao salvar(Transacao transacao) {
		return telemetria.medir("transacao", "salvar", () -> {
			boolean nova = transacao == null || transacao.id() == null;
			String acao = nova ? "TRANSACAO_CRIAR" : "TRANSACAO_ATUALIZAR";
			try {
				if (transacao == null) {
					throw new RegraNegocioException("Dados da transação não informados");
				}
				if (transacao.tipo() == null) {
					throw new RegraNegocioException("Informe o tipo da movimentação");
				}
				BigDecimal valor = Moeda.normalizar(transacao.valor());
				if (valor.signum() <= 0) {
					throw new RegraNegocioException("O valor da movimentação deve ser maior que zero");
				}
				if (transacao.data() == null) {
					throw new RegraNegocioException("Informe a data da movimentação");
				}
				if (transacao.contaId() == null) {
					throw new RegraNegocioException("Selecione a conta da movimentação");
				}
				if (contaRepository.findById(transacao.contaId()).isEmpty()) {
					throw new RegraNegocioException("Conta selecionada não encontrada");
				}
				String descricao = transacao.descricao() == null ? "" : transacao.descricao().trim();
				String categoria = transacao.categoria() == null || transacao.categoria().isBlank()
						? "Sem categoria"
						: transacao.categoria().trim();
				Transacao salva = repository.save(new Transacao(transacao.id(), transacao.tipo(), valor,
						transacao.data(), descricao, categoria, transacao.contaId(), transacao.contaNome()));
				if (nova) {
					telemetria.transacaoCriada();
				}
				Map<String, Object> metadados = new LinkedHashMap<>();
				metadados.put("tipo", salva.tipo());
				metadados.put("valor", salva.valor());
				metadados.put("data", salva.data());
				metadados.put("categoria", salva.categoria());
				metadados.put("contaId", salva.contaId());
				telemetria.auditSucesso(acao, "transacao", salva.id(),
						(nova ? "Transação criada: " : "Transação atualizada: ") + salva.tipo() + " "
								+ salva.valor(),
						metadados);
				return salva;
			} catch (RuntimeException e) {
				telemetria.auditFalha(acao, "transacao", transacao == null ? "" : transacao.id(),
						"Falha ao salvar transação", e);
				throw e;
			}
		});
	}

	public void excluir(Long id) {
		telemetria.medirAcao("transacao", "excluir", () -> {
			try {
				if (id == null) {
					return;
				}
				Optional<Transacao> existente = repository.findById(id);
				repository.deleteById(id);
				telemetria.transacaoExcluida();
				Map<String, Object> metadados = new LinkedHashMap<>();
				existente.ifPresent(t -> {
					metadados.put("tipo", t.tipo());
					metadados.put("valor", t.valor());
					metadados.put("categoria", t.categoria());
					metadados.put("contaId", t.contaId());
				});
				telemetria.auditSucesso("TRANSACAO_EXCLUIR", "transacao", id, "Transação excluída", metadados);
			} catch (RuntimeException e) {
				telemetria.auditFalha("TRANSACAO_EXCLUIR", "transacao", id, "Falha ao excluir transação", e);
				throw e;
			}
		});
	}
}
