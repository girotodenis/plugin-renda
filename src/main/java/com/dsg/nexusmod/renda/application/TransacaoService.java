package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class TransacaoService {

	private final TransacaoRepository repository;
	private final ContaRepository contaRepository;

	public TransacaoService(TransacaoRepository repository, ContaRepository contaRepository) {
		this.repository = repository;
		this.contaRepository = contaRepository;
	}

	public List<Transacao> listar(YearMonth mes, TipoTransacao tipo, Long contaId) {
		return repository.buscar(mes == null ? null : mes.toString(), tipo, contaId);
	}

	public List<Transacao> listarTodas() {
		return repository.buscar(null, null, null);
	}

	public Transacao salvar(Transacao transacao) {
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
		String categoria = transacao.categoria() == null || transacao.categoria().isBlank() ? "Sem categoria"
				: transacao.categoria().trim();
		return repository.save(new Transacao(transacao.id(), transacao.tipo(), valor, transacao.data(), descricao,
				categoria, transacao.contaId(), transacao.contaNome()));
	}

	public void excluir(Long id) {
		if (id != null) {
			repository.deleteById(id);
		}
	}
}
