package com.dsg.nexusmod.renda.presentation.dialog;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;

import com.dsg.nexusmod.renda.application.TransacaoOperacoes;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class TransacaoDialog extends AbstractFormDialog {

	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final String[] CATEGORIAS = { "Alimentação", "Salário", "Lazer", "Moradia", "Transporte", "Saúde",
			"Educação", "Investimentos", "Outros" };

	private final TransacaoOperacoes service;
	private final Transacao existente;
	private final List<Conta> contas;
	private final JComboBox<TipoTransacao> comboTipo = new JComboBox<>(TipoTransacao.values());
	private final JTextField campoValor = new JTextField(16);
	private final JTextField campoData = new JTextField(12);
	private final JTextField campoDescricao = new JTextField(22);
	private final JComboBox<String> comboCategoria = new JComboBox<>(CATEGORIAS);
	private final JComboBox<Conta> comboConta;

	public TransacaoDialog(Component pai, Transacao existente, List<Conta> contas, TransacaoOperacoes service) {
		super(pai, existente == null ? "Nova transação" : "Editar transação");
		this.service = service;
		this.existente = existente;
		this.contas = contas == null ? List.of() : List.copyOf(contas);
		this.comboConta = new JComboBox<>(this.contas.toArray(new Conta[0]));
		comboConta.setRenderer(rendererConta());
		comboCategoria.setEditable(true);

		if (existente != null) {
			comboTipo.setSelectedItem(existente.tipo());
			campoValor.setText(Moeda.formatar(existente.valor()));
			campoData.setText(DATA.format(existente.data()));
			campoDescricao.setText(existente.descricao());
			comboCategoria.setSelectedItem(existente.categoria());
			selecionarConta(existente.contaId());
		} else {
			comboTipo.setSelectedItem(TipoTransacao.SAIDA);
			campoData.setText(DATA.format(LocalDate.now()));
			comboCategoria.setSelectedItem("Outros");
		}
	}

	@Override
	protected void construirFormulario(JPanel formulario) {
		adicionarCampo(formulario, 0, "Tipo:", comboTipo);
		adicionarCampo(formulario, 1, "Valor (R$):", campoValor);
		adicionarCampo(formulario, 2, "Data (dd/MM/aaaa):", campoData);
		adicionarCampo(formulario, 3, "Descrição:", campoDescricao);
		adicionarCampo(formulario, 4, "Categoria:", comboCategoria);
		adicionarCampo(formulario, 5, "Conta:", comboConta);
	}

	@Override
	protected void salvar() {
		TipoTransacao tipo = (TipoTransacao) comboTipo.getSelectedItem();
		java.math.BigDecimal valor = Moeda.parse(campoValor.getText());
		LocalDate data;
		try {
			data = LocalDate.parse(campoData.getText().trim(), DATA);
		} catch (DateTimeParseException excecao) {
			throw new IllegalArgumentException("Data inválida. Use o formato dd/MM/aaaa");
		}
		Conta conta = (Conta) comboConta.getSelectedItem();
		if (conta == null) {
			throw new IllegalArgumentException("Cadastre ou selecione uma conta");
		}
		Object categoriaSelecionada = comboCategoria.getEditor().getItem();
		String categoria = categoriaSelecionada == null ? "" : categoriaSelecionada.toString();
		Transacao transacao = new Transacao(existente == null ? null : existente.id(), tipo, valor, data,
				campoDescricao.getText(), categoria, conta.id(), conta.nome());
		service.salvar(transacao);
	}

	private void selecionarConta(Long contaId) {
		if (contaId == null) {
			return;
		}
		for (int i = 0; i < contas.size(); i++) {
			if (contaId.equals(contas.get(i).id())) {
				comboConta.setSelectedIndex(i);
				return;
			}
		}
	}

	private static ListCellRenderer<? super Conta> rendererConta() {
		return new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof Conta conta) {
					setText(conta.nome());
				}
				return this;
			}
		};
	}
}
