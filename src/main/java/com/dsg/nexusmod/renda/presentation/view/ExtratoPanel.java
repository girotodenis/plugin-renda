package com.dsg.nexusmod.renda.presentation.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class ExtratoPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy");

	private final JComboBox<MesOpcao> comboMes = new JComboBox<>();
	private final JComboBox<TipoOpcao> comboTipo = new JComboBox<>();
	private final JComboBox<ContaOpcao> comboConta = new JComboBox<>();
	private final JButton novaTransacao = RendaUi.botaoPrimario("+ Nova transação");
	private final JButton editar = RendaUi.botaoSecundario("Editar");
	private final JButton excluir = RendaUi.botaoSecundario("Excluir");
	private final JLabel totalLabel = new JLabel(" ");
	private final DefaultTableModel tableModel;
	private final JTable tabela;
	private List<Transacao> transacoes = List.of();
	private boolean atualizandoFiltros;
	private Runnable onFiltroAlterado = () -> {
	};
	private Runnable onNovaTransacao = () -> {
	};
	private Runnable onEditar = () -> {
	};
	private Runnable onExcluir = () -> {
	};

	public ExtratoPanel() {
		setLayout(new BorderLayout(0, 16));
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		comboMes.setModel(criarModeloMeses());
		comboTipo.addItem(new TipoOpcao(null, "Todos os tipos"));
		comboTipo.addItem(new TipoOpcao(TipoTransacao.ENTRADA, "Entradas"));
		comboTipo.addItem(new TipoOpcao(TipoTransacao.SAIDA, "Saídas"));
		comboConta.addItem(new ContaOpcao(null, "Todas as contas"));

		comboMes.addActionListener(evento -> dispararFiltro());
		comboTipo.addActionListener(evento -> dispararFiltro());
		comboConta.addActionListener(evento -> dispararFiltro());

		add(RendaUi.cabecalho("Extrato", "Lançamentos em ordem cronológica com filtros por mês, tipo e banco",
				novaTransacao), BorderLayout.NORTH);

		JPanel barraFiltros = new JPanel(new BorderLayout(12, 8));
		barraFiltros.setOpaque(false);
		JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		filtros.setOpaque(false);
		filtros.add(new JLabel("Mês:"));
		filtros.add(comboMes);
		filtros.add(new JLabel("Tipo:"));
		filtros.add(comboTipo);
		filtros.add(new JLabel("Banco:"));
		filtros.add(comboConta);
		barraFiltros.add(filtros, BorderLayout.WEST);

		editar.setEnabled(false);
		excluir.setEnabled(false);
		JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		acoes.setOpaque(false);
		acoes.add(editar);
		acoes.add(excluir);
		barraFiltros.add(acoes, BorderLayout.EAST);

		tableModel = new DefaultTableModel(new Object[] { "", "Data", "Descrição", "Categoria", "Tipo", "Conta",
				"Valor" }, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tabela = new JTable(tableModel);
		tabela.setRowHeight(30);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.setShowVerticalLines(false);
		tabela.setGridColor(RendaUi.corBorda());
		tabela.setIntercellSpacing(new Dimension(0, 1));
		tabela.setFillsViewportHeight(true);
		tabela.getColumnModel().getColumn(0).setPreferredWidth(30);
		tabela.getColumnModel().getColumn(0).setMaxWidth(36);
		tabela.getColumnModel().getColumn(1).setPreferredWidth(90);
		tabela.getColumnModel().getColumn(2).setPreferredWidth(240);
		tabela.getColumnModel().getColumn(3).setPreferredWidth(120);
		tabela.getColumnModel().getColumn(4).setPreferredWidth(70);
		tabela.getColumnModel().getColumn(5).setPreferredWidth(130);
		tabela.getColumnModel().getColumn(6).setPreferredWidth(130);
		tabela.getColumnModel().getColumn(0).setCellRenderer(new IndicadorRenderer());
		tabela.getColumnModel().getColumn(6).setCellRenderer(new ValorRenderer());
		tabela.getColumnModel().getColumn(1).setCellRenderer(new DataRenderer());
		tabela.getSelectionModel().addListSelectionListener(evento -> atualizarBotoes());
		tabela.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evento) {
				if (evento.getClickCount() == 2 && getSelecionada() != null) {
					onEditar.run();
				}
			}
		});

		JPanel centro = new JPanel(new BorderLayout(0, 10));
		centro.setOpaque(false);
		centro.add(barraFiltros, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(tabela);
		scroll.setBorder(BorderFactory.createLineBorder(RendaUi.corBorda(), 1));
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		centro.add(scroll, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		totalLabel.setForeground(RendaUi.textoMudo());
		totalLabel.setFont(totalLabel.getFont().deriveFont(Font.PLAIN, 12f));
		totalLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
		add(totalLabel, BorderLayout.SOUTH);

		novaTransacao.addActionListener(evento -> onNovaTransacao.run());
		editar.addActionListener(evento -> onEditar.run());
		excluir.addActionListener(evento -> onExcluir.run());
	}

	public void setOnFiltroAlterado(Runnable acao) {
		this.onFiltroAlterado = acao == null ? () -> {
		} : acao;
	}

	public void setOnNovaTransacao(Runnable acao) {
		this.onNovaTransacao = acao == null ? () -> {
		} : acao;
	}

	public void setOnEditar(Runnable acao) {
		this.onEditar = acao == null ? () -> {
		} : acao;
	}

	public void setOnExcluir(Runnable acao) {
		this.onExcluir = acao == null ? () -> {
		} : acao;
	}

	public void atualizarContas(List<Conta> contas) {
		Long selecionadaId = getContaSelecionadaId();
		atualizandoFiltros = true;
		try {
			DefaultComboBoxModel<ContaOpcao> modelo = new DefaultComboBoxModel<>();
			modelo.addElement(new ContaOpcao(null, "Todas as contas"));
			for (Conta conta : contas) {
				modelo.addElement(new ContaOpcao(conta.id(), conta.nome()));
			}
			comboConta.setModel(modelo);
			if (selecionadaId != null) {
				for (int i = 0; i < modelo.getSize(); i++) {
					if (selecionadaId.equals(modelo.getElementAt(i).id())) {
						comboConta.setSelectedIndex(i);
						break;
					}
				}
			}
		} finally {
			atualizandoFiltros = false;
		}
	}

	public void atualizarTabela(List<Transacao> novasTransacoes) {
		this.transacoes = novasTransacoes == null ? List.of() : List.copyOf(novasTransacoes);
		tableModel.setRowCount(0);
		BigDecimal entradas = Moeda.ZERO;
		BigDecimal saidas = Moeda.ZERO;
		for (Transacao transacao : transacoes) {
			String descricao = transacao.descricao() == null || transacao.descricao().isBlank()
					? "(sem descrição)"
					: transacao.descricao();
			tableModel.addRow(new Object[] { "", RendaUi.data(transacao.data()), descricao, transacao.categoria(),
					transacao.tipo().rotulo(), transacao.contaNome() == null ? "" : transacao.contaNome(),
					Moeda.formatar(transacao.valor()) });
			if (transacao.tipo().isEntrada()) {
				entradas = entradas.add(transacao.valor());
			} else {
				saidas = saidas.add(transacao.valor());
			}
		}
		totalLabel.setText(transacoes.size() + " lançamento" + (transacoes.size() == 1 ? "" : "s")
				+ "   •   Entradas: " + Moeda.formatar(entradas) + "   •   Saídas: " + Moeda.formatar(saidas));
		atualizarBotoes();
		tabela.revalidate();
		tabela.repaint();
	}

	public YearMonth getMesSelecionado() {
		Object selecionado = comboMes.getSelectedItem();
		return selecionado instanceof MesOpcao opcao ? opcao.mes() : null;
	}

	public TipoTransacao getTipoSelecionado() {
		Object selecionado = comboTipo.getSelectedItem();
		return selecionado instanceof TipoOpcao opcao ? opcao.tipo() : null;
	}

	public Long getContaSelecionadaId() {
		Object selecionado = comboConta.getSelectedItem();
		return selecionado instanceof ContaOpcao opcao ? opcao.id() : null;
	}

	public Transacao getSelecionada() {
		int linha = tabela.getSelectedRow();
		if (linha < 0 || linha >= transacoes.size()) {
			return null;
		}
		return transacoes.get(linha);
	}

	public JTable getTabela() {
		return tabela;
	}

	private void dispararFiltro() {
		if (!atualizandoFiltros) {
			onFiltroAlterado.run();
		}
	}

	private void atualizarBotoes() {
		boolean temSelecao = getSelecionada() != null;
		editar.setEnabled(temSelecao);
		excluir.setEnabled(temSelecao);
	}

	private static DefaultComboBoxModel<MesOpcao> criarModeloMeses() {
		DefaultComboBoxModel<MesOpcao> modelo = new DefaultComboBoxModel<>();
		modelo.addElement(new MesOpcao(null, "Todos os meses"));
		YearMonth atual = YearMonth.now();
		for (int i = 0; i < 12; i++) {
			YearMonth mes = atual.minusMonths(i);
			modelo.addElement(new MesOpcao(mes, MES.format(mes)));
		}
		modelo.setSelectedItem(modelo.getElementAt(1));
		return modelo;
	}

	private final class IndicadorRenderer extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(CENTER);
			Transacao transacao = row >= 0 && row < transacoes.size() ? transacoes.get(row) : null;
			if (transacao != null) {
				setText(transacao.tipo().isEntrada() ? "▲" : "▼");
				if (!isSelected) {
					setForeground(transacao.tipo().isEntrada() ? RendaUi.VERDE : RendaUi.VERMELHO);
				}
			}
			return this;
		}
	}

	private final class ValorRenderer extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(RIGHT);
			setFont(table.getFont().deriveFont(Font.BOLD));
			Transacao transacao = row >= 0 && row < transacoes.size() ? transacoes.get(row) : null;
			if (transacao != null) {
				String prefixo = transacao.tipo().isEntrada() ? "+ " : "- ";
				setText(prefixo + Moeda.formatar(transacao.valor()));
				if (!isSelected) {
					setForeground(transacao.tipo().isEntrada() ? RendaUi.VERDE : RendaUi.VERMELHO);
				}
			}
			return this;
		}
	}

	private final class DataRenderer extends DefaultTableCellRenderer {

		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			setHorizontalAlignment(CENTER);
			return this;
		}
	}

	private record MesOpcao(YearMonth mes, String rotulo) {
		@Override
		public String toString() {
			return rotulo;
		}
	}

	private record TipoOpcao(TipoTransacao tipo, String rotulo) {
		@Override
		public String toString() {
			return rotulo;
		}
	}

	private record ContaOpcao(Long id, String nome) {
		@Override
		public String toString() {
			return nome;
		}
	}
}
