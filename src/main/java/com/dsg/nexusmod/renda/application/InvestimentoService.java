package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.telemetry.Auditoria;
import com.dsg.nexusmod.telemetry.AuditoriaInput;
import com.dsg.nexusmod.telemetry.Telemetria;

public class InvestimentoService implements InvestimentoOperacoes {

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

	@Override
	public List<Investimento> listar() {
		return repository.findAll();
	}

	@Override
	@Telemetria("investimento")
	@Auditoria(value = "salvarInvestimento", categoria = RendaTelemetria.CATEGORIA)
	public Investimento salvar(@AuditoriaInput Investimento investimento) {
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
		if (investimento.id() == null) {
			telemetria.investimentoCriado();
		}
		return salvo;
	}

	@Override
	@Telemetria(value = "investimento", operacao = "atualizar_valor")
	@Auditoria(value = "atualizarValorInvestimento", categoria = RendaTelemetria.CATEGORIA)
	public Investimento atualizarValor(@AuditoriaInput Long id,
			@AuditoriaInput("valorAtual") BigDecimal valorAtual) {
		if (id == null) {
			throw new RegraNegocioException("Investimento não informado");
		}
		BigDecimal valor = Moeda.normalizar(valorAtual);
		if (valor.signum() < 0) {
			throw new RegraNegocioException("O valor atual do investimento não pode ser negativo");
		}
		repository.findById(id)
				.orElseThrow(() -> new RegraNegocioException("Investimento não encontrado"));
		return repository.atualizarValor(id, valor);
	}

	@Override
	@Telemetria(value = "investimento", operacao = "excluir")
	@Auditoria(value = "excluirInvestimento", categoria = RendaTelemetria.CATEGORIA)
	public void excluir(@AuditoriaInput Long id) {
		if (id == null) {
			return;
		}
		repository.deleteById(id);
		telemetria.investimentoExcluido();
	}

	@Override
	public List<FatiaGrafico> distribuicaoPorInstituicao() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::contaNome);
	}

	@Override
	public List<FatiaGrafico> distribuicaoPorAtivo() {
		return Distribuicao.agrupar(repository.findAll(), Investimento::ativo);
	}
}
