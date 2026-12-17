package com.dsg.nexusmod.renda.presentation.dialog;

import java.awt.Component;

import javax.swing.JPanel;
import javax.swing.JTextField;

import com.dsg.nexusmod.renda.application.ContaOperacoes;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;

public class ContaDialog extends AbstractFormDialog {

	private static final long serialVersionUID = 1L;

	private final ContaOperacoes service;
	private final Conta existente;
	private final JTextField campoNome = new JTextField(22);
	private final JTextField campoSaldoInicial = new JTextField(14);
	private Conta contaSalva;

	public ContaDialog(Component pai, Conta existente, ContaOperacoes service) {
		super(pai, existente == null ? "Nova instituição financeira" : "Editar instituição");
		this.service = service;
		this.existente = existente;
		if (existente != null) {
			campoNome.setText(existente.nome());
			campoSaldoInicial.setText(Moeda.formatar(existente.saldoInicial()));
		} else {
			campoSaldoInicial.setText("0,00");
		}
	}

	public Conta getContaSalva() {
		return contaSalva;
	}

	@Override
	protected void construirFormulario(JPanel formulario) {
		adicionarCampo(formulario, 0, "Nome da instituição:", campoNome);
		adicionarCampo(formulario, 1, "Saldo inicial (R$):", campoSaldoInicial);
	}

	@Override
	protected void salvar() {
		Conta conta = new Conta(existente == null ? null : existente.id(), campoNome.getText(),
				Moeda.parse(campoSaldoInicial.getText()), null);
		contaSalva = service.salvar(conta);
	}
}
