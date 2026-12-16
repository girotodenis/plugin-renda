package com.dsg.nexusmod.renda.presentation.controller;

import java.time.YearMonth;
import java.util.List;

import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.presentation.dialog.TransacaoDialog;
import com.dsg.nexusmod.renda.presentation.view.DashboardPanel;
import com.dsg.nexusmod.ui.TaskNotificationType;

public class DashboardController extends RendaControllerSupport<DashboardPanel> {

	public DashboardController(RendaServices services) {
		super(new DashboardPanel(), services);
		panel.setOnNovaTransacao(this::novaTransacao);
	}

	@Override
	protected void carregar() {
		try {
			panel.atualizar(services.dashboard().resumo(YearMonth.now()));
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void novaTransacao() {
		try {
			List<Conta> contas = services.contas().listar();
			if (contas.isEmpty()) {
				avisar("Cadastre uma conta em 'Carteira e Bancos' antes de registrar uma transação.");
				return;
			}
			TransacaoDialog dialog = new TransacaoDialog(panel, null, contas, services.transacoes());
			if (dialog.abrir()) {
				notificar("Transação registrada com sucesso", TaskNotificationType.SUCCESS);
				carregar();
			}
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}
}
