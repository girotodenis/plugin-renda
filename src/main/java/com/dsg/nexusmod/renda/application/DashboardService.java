package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.ResumoFinanceiro;
import com.dsg.nexusmod.renda.domain.ResumoMensal;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class DashboardService {

	private static final int MESES_HISTORICO = 6;

	private final ContaRepository contaRepository;
	private final TransacaoRepository transacaoRepository;
	private final InvestimentoRepository investimentoRepository;
	private final RendaTelemetria telemetria;

	public DashboardService(ContaRepository contaRepository, TransacaoRepository transacaoRepository,
			InvestimentoRepository investimentoRepository) {
		this(contaRepository, transacaoRepository, investimentoRepository, RendaTelemetria.noop());
	}

	public DashboardService(ContaRepository contaRepository, TransacaoRepository transacaoRepository,
			InvestimentoRepository investimentoRepository, RendaTelemetria telemetria) {
		this.contaRepository = contaRepository;
		this.transacaoRepository = transacaoRepository;
		this.investimentoRepository = investimentoRepository;
		this.telemetria = telemetria == null ? RendaTelemetria.noop() : telemetria;
	}

	public ResumoFinanceiro resumo(YearMonth mesReferencia) {
		return telemetria.medir("dashboard", "resumo", () -> {
			YearMonth mes = mesReferencia == null ? YearMonth.now() : mesReferencia;

			List<Conta> contas = contaRepository.findAll();
			BigDecimal saldoContas = contas.stream().map(Conta::saldoAtual).reduce(Moeda.ZERO, BigDecimal::add);

			List<Investimento> investimentos = investimentoRepository.findAll();
			BigDecimal totalInvestido = investimentos.stream().map(Investimento::valorAtual).reduce(Moeda.ZERO,
					BigDecimal::add);

			List<Transacao> transacoes = transacaoRepository.buscar(null, null, null);
			Map<YearMonth, BigDecimal[]> totaisPorMes = new HashMap<>();
			for (Transacao transacao : transacoes) {
				if (transacao.data() == null) {
					continue;
				}
				BigDecimal[] totais = totaisPorMes.computeIfAbsent(YearMonth.from(transacao.data()),
						chave -> new BigDecimal[] { Moeda.ZERO, Moeda.ZERO });
				int indice = transacao.tipo() == TipoTransacao.ENTRADA ? 0 : 1;
				totais[indice] = totais[indice].add(transacao.valor());
			}

			BigDecimal[] totaisMes = totaisPorMes.getOrDefault(mes, new BigDecimal[] { Moeda.ZERO, Moeda.ZERO });
			List<ResumoMensal> historico = new ArrayList<>();
			for (int i = MESES_HISTORICO - 1; i >= 0; i--) {
				YearMonth referencia = mes.minusMonths(i);
				BigDecimal[] totais = totaisPorMes.getOrDefault(referencia,
						new BigDecimal[] { Moeda.ZERO, Moeda.ZERO });
				historico.add(new ResumoMensal(referencia, totais[0], totais[1]));
			}

			List<FatiaGrafico> porInstituicao = Distribuicao.agrupar(investimentos,
					investimento -> investimento.contaNome() == null ? "Sem instituição" : investimento.contaNome());
			List<FatiaGrafico> porAtivo = Distribuicao.agrupar(investimentos, Investimento::ativo);

			BigDecimal saldoNormalizado = Moeda.normalizar(saldoContas);
			BigDecimal investidoNormalizado = Moeda.normalizar(totalInvestido);
			BigDecimal entradasMes = Moeda.normalizar(totaisMes[0]);
			BigDecimal saidasMes = Moeda.normalizar(totaisMes[1]);
			return new ResumoFinanceiro(saldoNormalizado, investidoNormalizado,
					Moeda.normalizar(saldoNormalizado.add(investidoNormalizado)), entradasMes, saidasMes, mes,
					porInstituicao, porAtivo, historico);
		});
	}
}
