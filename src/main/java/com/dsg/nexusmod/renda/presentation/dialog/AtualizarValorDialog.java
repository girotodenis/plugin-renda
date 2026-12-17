package com.dsg.nexusmod.renda.presentation.dialog;

import java.awt.Component;

import javax.swing.JPanel;
import javax.swing.JTextField;

import com.dsg.nexusmod.renda.application.InvestimentoOperacoes;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;

public class AtualizarValorDialog extends AbstractFormDialog {

	private static final long serialVersionUID = 1L;

	private final Investimento investimento;
	private final InvestimentoOperacoes service;
	private final JTextField campoValor = new JTextField(16);

	public AtualizarValorDialog(Component pai, Investimento investimento, InvestimentoOperacoes service) {
		super(pai, "Atualizar valor — " + investimento.ativo());
		this.investimento = investimento;
		this.service = service;
		campoValor.setText(Moeda.formatar(investimento.valorAtual()));
	}

	@Override
	protected void construirFormulario(JPanel formulario) {
		adicionarCampo(formulario, 0, investimento.ativo() + " em " + investimento.contaNome() + " (R$):",
				campoValor);
	}

	@Override
	protected void salvar() {
		service.atualizarValor(investimento.id(), Moeda.parse(campoValor.getText()));
	}
}
