package com.dsg.nexusmod.renda.presentation.dialog;

import java.awt.Component;
import java.time.LocalDate;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;

import com.dsg.nexusmod.renda.application.InvestimentoOperacoes;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;

public class InvestimentoDialog extends AbstractFormDialog {

	private static final long serialVersionUID = 1L;
	private static final String[] ATIVOS = { "CDB", "Ações", "FIIs", "Tesouro Direto", "Reserva de Emergência",
			"Fundo de Investimento", "Outros" };

	private final InvestimentoOperacoes service;
	private final Investimento existente;
	private final List<Conta> contas;
	private final Long contaPadraoId;
	private final JComboBox<String> comboAtivo = new JComboBox<>(ATIVOS);
	private final JComboBox<Conta> comboConta;
	private final JTextField campoValor = new JTextField(16);

	public InvestimentoDialog(Component pai, Investimento existente, Long contaPadraoId, List<Conta> contas,
			InvestimentoOperacoes service) {
		super(pai, existente == null ? "Novo investimento" : "Editar investimento");
		this.service = service;
		this.existente = existente;
		this.contas = contas == null ? List.of() : List.copyOf(contas);
		this.contaPadraoId = existente != null ? existente.contaId() : contaPadraoId;
		this.comboConta = new JComboBox<>(this.contas.toArray(new Conta[0]));
		comboConta.setRenderer(rendererConta());
		comboAtivo.setEditable(true);

		if (existente != null) {
			comboAtivo.setSelectedItem(existente.ativo());
			campoValor.setText(Moeda.formatar(existente.valorAtual()));
		} else {
			comboAtivo.setSelectedItem("CDB");
		}
		selecionarConta(this.contaPadraoId);
	}

	@Override
	protected void construirFormulario(JPanel formulario) {
		adicionarCampo(formulario, 0, "Ativo / produto:", comboAtivo);
		adicionarCampo(formulario, 1, "Instituição:", comboConta);
		adicionarCampo(formulario, 2, "Valor atual (R$):", campoValor);
	}

	@Override
	protected void salvar() {
		Object ativoSelecionado = comboAtivo.getEditor().getItem();
		String ativo = ativoSelecionado == null ? "" : ativoSelecionado.toString();
		Conta conta = (Conta) comboConta.getSelectedItem();
		if (conta == null) {
			throw new IllegalArgumentException("Cadastre ou selecione uma instituição");
		}
		Investimento investimento = new Investimento(existente == null ? null : existente.id(), ativo, conta.id(),
				conta.nome(), Moeda.parse(campoValor.getText()), LocalDate.now());
		service.salvar(investimento);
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
