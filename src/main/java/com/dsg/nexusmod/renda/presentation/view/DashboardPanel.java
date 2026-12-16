package com.dsg.nexusmod.renda.presentation.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;

import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.ResumoFinanceiro;
import com.dsg.nexusmod.renda.presentation.view.chart.BarChartPanel;
import com.dsg.nexusmod.renda.presentation.view.chart.DonutChartPanel;

public class DashboardPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
	private final BarChartPanel graficoFluxo = new BarChartPanel();
	private final DonutChartPanel graficoInstituicoes = new DonutChartPanel();
	private final JButton novaTransacao = RendaUi.botaoPrimario("+ Nova transação");

	public DashboardPanel() {
		setLayout(new BorderLayout(0, 16));
		setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
		cards.setOpaque(false);
		cards.setAlignmentX(LEFT_ALIGNMENT);
		cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

		graficoInstituicoes.setTextoVazio("Sem investimentos cadastrados");

		add(RendaUi.cabecalho("Visão geral",
				"Resumo do seu saldo disponível, patrimônio investido e movimentações do mês", novaTransacao),
				BorderLayout.NORTH);

		JPanel conteudo = RendaUi.painelVertical();
		conteudo.add(cards);
		conteudo.add(Box.createVerticalStrut(16));

		JPanel graficos = new JPanel(new GridLayout(1, 2, 12, 0));
		graficos.setOpaque(false);
		graficos.setAlignmentX(LEFT_ALIGNMENT);
		graficos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

		JPanel cardFluxo = RendaUi.cartao(new BorderLayout(0, 8));
		cardFluxo.add(RendaUi.secao("Entradas x Saídas — últimos 6 meses"), BorderLayout.NORTH);
		cardFluxo.add(graficoFluxo, BorderLayout.CENTER);

		JPanel cardInstituicoes = RendaUi.cartao(new BorderLayout(0, 8));
		cardInstituicoes.add(RendaUi.secao("Investimentos por instituição"), BorderLayout.NORTH);
		cardInstituicoes.add(graficoInstituicoes, BorderLayout.CENTER);

		graficos.add(cardFluxo);
		graficos.add(cardInstituicoes);
		conteudo.add(graficos);
		conteudo.add(Box.createVerticalGlue());

		add(RendaUi.scrollVertical(conteudo), BorderLayout.CENTER);
	}

	public void setOnNovaTransacao(Runnable acao) {
		novaTransacao.addActionListener(evento -> acao.run());
	}

	public void atualizar(ResumoFinanceiro resumo) {
		cards.removeAll();
		cards.add(RendaUi.cartaoResumo("Saldo em conta", Moeda.formatar(resumo.saldoContas()), RendaUi.AZUL,
				"Disponível nas instituições"));
		cards.add(RendaUi.cartaoResumo("Total investido", Moeda.formatar(resumo.totalInvestido()), RendaUi.ROXO,
				"Patrimônio investido"));
		cards.add(RendaUi.cartaoResumo("Patrimônio total", Moeda.formatar(resumo.patrimonioTotal()), RendaUi.VERDE,
				"Contas + investimentos"));
		cards.add(RendaUi.cartaoResumoMes(resumo.entradasMes(), resumo.saidasMes()));
		cards.revalidate();
		cards.repaint();
		graficoFluxo.setDados(resumo.historicoMensal());
		graficoInstituicoes.setDados(resumo.investimentosPorInstituicao());
	}
}
