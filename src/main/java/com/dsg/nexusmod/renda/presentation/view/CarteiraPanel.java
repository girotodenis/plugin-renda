package com.dsg.nexusmod.renda.presentation.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.presentation.view.chart.DonutChartPanel;

public class CarteiraPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private final JButton novaConta = RendaUi.botaoPrimario("+ Nova conta");
	private final JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
	private final DonutChartPanel graficoAtivos = new DonutChartPanel();
	private final JPanel listaInstituicoes = new JPanel(new GridBagLayout());

	private Runnable onNovaConta = () -> {
	};
	private Consumer<Conta> onEditarConta = conta -> {
	};
	private Consumer<Conta> onExcluirConta = conta -> {
	};
	private Consumer<Conta> onNovoInvestimento = conta -> {
	};
	private Consumer<Investimento> onAtualizarInvestimento = investimento -> {
	};
	private Consumer<Investimento> onEditarInvestimento = investimento -> {
	};
	private Consumer<Investimento> onExcluirInvestimento = investimento -> {
	};

	public CarteiraPanel() {
		setLayout(new BorderLayout(0, 16));
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		cards.setOpaque(false);
		cards.setAlignmentX(Component.LEFT_ALIGNMENT);
		cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

		graficoAtivos.setTextoVazio("Sem investimentos cadastrados");
		listaInstituicoes.setOpaque(false);
		listaInstituicoes.setAlignmentX(Component.LEFT_ALIGNMENT);

		add(RendaUi.cabecalho("Carteira e Bancos",
				"Instituições financeiras, saldos e investimentos agrupados por banco ou corretora", novaConta),
				BorderLayout.NORTH);

		JPanel conteudo = RendaUi.painelVertical();
		conteudo.add(cards);
		conteudo.add(Box.createVerticalStrut(16));

		JPanel cardGrafico = RendaUi.cartao(new BorderLayout(0, 8));
		cardGrafico.setAlignmentX(Component.LEFT_ALIGNMENT);
		cardGrafico.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
		cardGrafico.add(RendaUi.secao("Investimentos por ativo"), BorderLayout.NORTH);
		cardGrafico.add(graficoAtivos, BorderLayout.CENTER);
		conteudo.add(cardGrafico);
		conteudo.add(Box.createVerticalStrut(16));

		JLabel secao = RendaUi.secao("Instituições e investimentos");
		secao.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
		conteudo.add(secao);
		conteudo.add(listaInstituicoes);

		add(RendaUi.scrollVertical(conteudo), BorderLayout.CENTER);

		novaConta.addActionListener(evento -> onNovaConta.run());
	}

	public void setOnNovaConta(Runnable acao) {
		this.onNovaConta = acao == null ? () -> {
		} : acao;
	}

	public void setOnEditarConta(Consumer<Conta> acao) {
		this.onEditarConta = acao == null ? conta -> {
		} : acao;
	}

	public void setOnExcluirConta(Consumer<Conta> acao) {
		this.onExcluirConta = acao == null ? conta -> {
		} : acao;
	}

	public void setOnNovoInvestimento(Consumer<Conta> acao) {
		this.onNovoInvestimento = acao == null ? conta -> {
		} : acao;
	}

	public void setOnAtualizarInvestimento(Consumer<Investimento> acao) {
		this.onAtualizarInvestimento = acao == null ? investimento -> {
		} : acao;
	}

	public void setOnEditarInvestimento(Consumer<Investimento> acao) {
		this.onEditarInvestimento = acao == null ? investimento -> {
		} : acao;
	}

	public void setOnExcluirInvestimento(Consumer<Investimento> acao) {
		this.onExcluirInvestimento = acao == null ? investimento -> {
		} : acao;
	}

	public void atualizar(List<Conta> contas, Map<Long, List<Investimento>> investimentosPorConta,
			BigDecimal saldoTotal, BigDecimal totalInvestido, List<FatiaGrafico> porAtivo) {
		cards.removeAll();
		cards.add(RendaUi.cartaoResumo("Saldo em conta", Moeda.formatar(saldoTotal), RendaUi.AZUL,
				"Disponível nas instituições"));
		cards.add(RendaUi.cartaoResumo("Total investido", Moeda.formatar(totalInvestido), RendaUi.ROXO,
				"Patrimônio investido"));
		cards.add(RendaUi.cartaoResumo("Patrimônio total",
				Moeda.formatar(saldoTotal.add(totalInvestido)), RendaUi.VERDE, "Contas + investimentos"));
		cards.revalidate();
		cards.repaint();

		graficoAtivos.setDados(porAtivo);

		listaInstituicoes.removeAll();
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.weightx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.anchor = GridBagConstraints.NORTHWEST;
		gbc.insets = new Insets(0, 0, 12, 0);
		int linha = 0;

		if (contas == null || contas.isEmpty()) {
			gbc.gridy = linha++;
			listaInstituicoes.add(criarEstadoVazio(), gbc);
		} else {
			for (Conta conta : contas) {
				List<Investimento> investimentos = investimentosPorConta == null ? List.of()
						: investimentosPorConta.getOrDefault(conta.id(), List.of());
				gbc.gridy = linha++;
				listaInstituicoes.add(criarCardInstituicao(conta, investimentos), gbc);
			}
		}
		gbc.gridy = linha;
		gbc.weighty = 1;
		gbc.fill = GridBagConstraints.BOTH;
		gbc.insets = new Insets(0, 0, 0, 0);
		JPanel preenchimento = new JPanel();
		preenchimento.setOpaque(false);
		listaInstituicoes.add(preenchimento, gbc);

		listaInstituicoes.revalidate();
		listaInstituicoes.repaint();
	}

	private JPanel criarEstadoVazio() {
		JPanel card = RendaUi.cartao(new BorderLayout(12, 0));
		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		JLabel titulo = new JLabel("Você ainda não cadastrou instituições financeiras");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel descricao = RendaUi.textoMudo("Adicione um banco ou corretora com o saldo inicial para começar.");
		descricao.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
		textos.add(titulo);
		textos.add(descricao);
		card.add(textos, BorderLayout.CENTER);
		JButton cadastrar = RendaUi.botaoPrimario("Cadastrar conta");
		cadastrar.addActionListener(evento -> onNovaConta.run());
		card.add(cadastrar, BorderLayout.EAST);
		return card;
	}

	private JPanel criarCardInstituicao(Conta conta, List<Investimento> investimentos) {
		JPanel card = RendaUi.cartao(new BorderLayout(0, 12));

		JPanel topo = new JPanel(new BorderLayout(12, 0));
		topo.setOpaque(false);
		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		JLabel nome = new JLabel(conta.nome());
		nome.setFont(nome.getFont().deriveFont(Font.BOLD, 16f));
		nome.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel saldos = new JLabel("Saldo inicial: " + Moeda.formatar(conta.saldoInicial()) + "   •   Saldo atual: "
				+ Moeda.formatar(conta.saldoAtual()));
		saldos.setFont(saldos.getFont().deriveFont(Font.PLAIN, 12f));
		saldos.setForeground(conta.saldoAtual().signum() < 0 ? RendaUi.VERMELHO : RendaUi.AZUL);
		saldos.setBorder(BorderFactory.createEmptyBorder(3, 0, 0, 0));
		saldos.setAlignmentX(Component.LEFT_ALIGNMENT);
		textos.add(nome);
		textos.add(saldos);
		topo.add(textos, BorderLayout.CENTER);

		JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		acoes.setOpaque(false);
		JButton novoInvestimento = RendaUi.botaoSecundario("+ Investimento");
		novoInvestimento.addActionListener(evento -> onNovoInvestimento.accept(conta));
		JButton editar = RendaUi.botaoSecundario("Editar");
		editar.addActionListener(evento -> onEditarConta.accept(conta));
		JButton excluir = RendaUi.botaoSecundario("Excluir");
		excluir.addActionListener(evento -> onExcluirConta.accept(conta));
		acoes.add(novoInvestimento);
		acoes.add(editar);
		acoes.add(excluir);
		topo.add(acoes, BorderLayout.EAST);
		card.add(topo, BorderLayout.NORTH);

		if (investimentos.isEmpty()) {
			JLabel vazio = RendaUi.textoMudo("Nenhum investimento nesta instituição.");
			vazio.setBorder(BorderFactory.createEmptyBorder(0, 2, 2, 0));
			card.add(vazio, BorderLayout.CENTER);
		} else {
			JPanel lista = new JPanel();
			lista.setOpaque(false);
			lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
			for (Investimento investimento : investimentos) {
				lista.add(criarLinhaInvestimento(investimento));
			}
			card.add(lista, BorderLayout.CENTER);
		}
		return card;
	}

	private JPanel criarLinhaInvestimento(Investimento investimento) {
		JPanel linha = new JPanel(new BorderLayout(8, 0));
		linha.setOpaque(false);
		linha.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
		linha.setAlignmentX(Component.LEFT_ALIGNMENT);
		linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

		JPanel identificacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		identificacao.setOpaque(false);
		JLabel ativo = new JLabel(investimento.ativo());
		ativo.setFont(ativo.getFont().deriveFont(Font.BOLD, 13f));
		JLabel atualizado = new JLabel("Atualizado em " + RendaUi.data(investimento.atualizadoEm()));
		atualizado.setFont(atualizado.getFont().deriveFont(Font.PLAIN, 11f));
		atualizado.setForeground(RendaUi.textoMudo());
		identificacao.add(ativo);
		identificacao.add(atualizado);
		linha.add(identificacao, BorderLayout.WEST);

		JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		direita.setOpaque(false);
		JLabel valor = new JLabel(Moeda.formatar(investimento.valorAtual()));
		valor.setFont(valor.getFont().deriveFont(Font.BOLD, 13f));
		valor.setForeground(RendaUi.ROXO);
		JButton atualizar = RendaUi.botaoSecundario("Atualizar valor");
		atualizar.addActionListener(evento -> onAtualizarInvestimento.accept(investimento));
		JButton editar = RendaUi.botaoSecundario("Editar");
		editar.addActionListener(evento -> onEditarInvestimento.accept(investimento));
		JButton excluir = RendaUi.botaoSecundario("Excluir");
		excluir.addActionListener(evento -> onExcluirInvestimento.accept(investimento));
		direita.add(valor);
		direita.add(atualizar);
		direita.add(editar);
		direita.add(excluir);
		linha.add(direita, BorderLayout.EAST);
		return linha;
	}
}
