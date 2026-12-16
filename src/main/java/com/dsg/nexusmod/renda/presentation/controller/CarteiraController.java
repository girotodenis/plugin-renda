package com.dsg.nexusmod.renda.presentation.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.presentation.dialog.AtualizarValorDialog;
import com.dsg.nexusmod.renda.presentation.dialog.ContaDialog;
import com.dsg.nexusmod.renda.presentation.dialog.InvestimentoDialog;
import com.dsg.nexusmod.renda.presentation.view.CarteiraPanel;
import com.dsg.nexusmod.ui.TaskNotificationType;

public class CarteiraController extends RendaControllerSupport<CarteiraPanel> {

	public CarteiraController(RendaServices services) {
		super(new CarteiraPanel(), services);
		panel.setOnNovaConta(this::novaConta);
		panel.setOnEditarConta(this::editarConta);
		panel.setOnExcluirConta(this::excluirConta);
		panel.setOnNovoInvestimento(this::novoInvestimento);
		panel.setOnAtualizarInvestimento(this::atualizarValorInvestimento);
		panel.setOnEditarInvestimento(this::editarInvestimento);
		panel.setOnExcluirInvestimento(this::excluirInvestimento);
	}

	@Override
	protected void carregar() {
		try {
			List<Conta> contas = services.contas().listar();
			List<Investimento> investimentos = services.investimentos().listar();
			Map<Long, List<Investimento>> porConta = new LinkedHashMap<>();
			for (Investimento investimento : investimentos) {
				porConta.computeIfAbsent(investimento.contaId(), chave -> new ArrayList<>()).add(investimento);
			}
			BigDecimal saldoTotal = contas.stream().map(Conta::saldoAtual).reduce(Moeda.ZERO, BigDecimal::add);
			BigDecimal totalInvestido = investimentos.stream().map(Investimento::valorAtual).reduce(Moeda.ZERO,
					BigDecimal::add);
			panel.atualizar(contas, porConta, saldoTotal, totalInvestido,
					services.investimentos().distribuicaoPorAtivo());
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void novaConta() {
		ContaDialog dialog = new ContaDialog(panel, null, services.contas());
		if (dialog.abrir()) {
			Conta salva = dialog.getContaSalva();
			if (salva != null) {
				services.publicarCarteiraAlterada(salva.id(), salva.nome());
			}
			notificar("Instituição cadastrada", TaskNotificationType.SUCCESS);
			carregar();
		}
	}

	private void editarConta(Conta conta) {
		ContaDialog dialog = new ContaDialog(panel, conta, services.contas());
		if (dialog.abrir()) {
			Conta salva = dialog.getContaSalva();
			if (salva != null) {
				services.publicarCarteiraAlterada(salva.id(), salva.nome());
			}
			notificar("Instituição atualizada", TaskNotificationType.SUCCESS);
			carregar();
		}
	}

	private void excluirConta(Conta conta) {
		if (!confirmar("Excluir a instituição '" + conta.nome() + "'?\n"
				+ "Contas com transações ou investimentos vinculados não podem ser excluídas.")) {
			return;
		}
		try {
			services.contas().excluir(conta.id());
			services.publicarCarteiraAlterada(conta.id(), conta.nome());
			notificar("Instituição excluída", TaskNotificationType.SUCCESS);
			carregar();
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void novoInvestimento(Conta conta) {
		try {
			InvestimentoDialog dialog = new InvestimentoDialog(panel, null, conta.id(),
					services.contas().listar(), services.investimentos());
			if (dialog.abrir()) {
				notificar("Investimento cadastrado", TaskNotificationType.SUCCESS);
				carregar();
			}
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void atualizarValorInvestimento(Investimento investimento) {
		AtualizarValorDialog dialog = new AtualizarValorDialog(panel, investimento, services.investimentos());
		if (dialog.abrir()) {
			notificar("Valor do investimento atualizado", TaskNotificationType.SUCCESS);
			carregar();
		}
	}

	private void editarInvestimento(Investimento investimento) {
		try {
			InvestimentoDialog dialog = new InvestimentoDialog(panel, investimento, investimento.contaId(),
					services.contas().listar(), services.investimentos());
			if (dialog.abrir()) {
				notificar("Investimento atualizado", TaskNotificationType.SUCCESS);
				carregar();
			}
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}

	private void excluirInvestimento(Investimento investimento) {
		if (!confirmar("Excluir o investimento '" + investimento.ativo() + "' de " + investimento.contaNome() + "?")) {
			return;
		}
		try {
			services.investimentos().excluir(investimento.id());
			notificar("Investimento excluído", TaskNotificationType.SUCCESS);
			carregar();
		} catch (RuntimeException excecao) {
			tratarErro(excecao);
		}
	}
}
