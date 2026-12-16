package com.dsg.nexusmod.renda.presentation.controller;

import java.util.List;

import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Transacao;
import com.dsg.nexusmod.renda.presentation.dialog.TransacaoDialog;
import com.dsg.nexusmod.renda.presentation.view.ExtratoPanel;
import com.dsg.nexusmod.ui.TaskNotificationType;

public class ExtratoController extends RendaControllerSupport<ExtratoPanel> {

	public ExtratoController(RendaServices services) {
		super(new ExtratoPanel(), services);
		panel.setOnFiltroAlterado(this::carregar);
		panel.setOnNovaTransacao(this::novaTransacao);
		panel.setOnEditar(this::editarSelecionada);
		panel.setOnExcluir(this::excluirSelecionada);
	}

	@Override
	protected void carregar() {
		try {
			panel.atualizarContas(services.contas().listar());
			panel.atualizarTabela(services.transacoes().listar(panel.getMesSelecionado(),
					panel.getTipoSelecionado(), panel.getContaSelecionadaId()));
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

	private void editarSelecionada() {
		Transacao selecionada = panel.getSelecionada();
		if (selecionada == null) {
			return;
		}
		try {
			List<Conta> contas = services.contas().listar();
			if (contas.isEmpty()) {
				avisar("Não há contas cadastradas para vincular à transação.");
				return;
			}
			TransacaoDialog dialog = new TransacaoDialog(panel, selecionada, contas, services.transacoes());
			if (dialog.abrir()) {
				notificar("Transação atualizada", TaskNotificationType.SUCCESS);
				carregar();
			}
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void excluirSelecionada() {
		Transacao selecionada = panel.getSelecionada();
		if (selecionada == null) {
			return;
		}
		String descricao = selecionada.descricao() == null || selecionada.descricao().isBlank() ? "esta transação"
				: "'" + selecionada.descricao() + "'";
		if (!confirmar("Excluir " + descricao + "?")) {
			return;
		}
		try {
			services.transacoes().excluir(selecionada.id());
			notificar("Transação excluída", TaskNotificationType.SUCCESS);
			carregar();
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}
}
