package com.dsg.nexusmod.renda.application;

import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.EventBus;

public record RendaServices(ContaOperacoes contas, TransacaoOperacoes transacoes,
		InvestimentoOperacoes investimentos, DashboardOperacoes dashboard, EventBus events) {

	public void publicarCarteiraAlterada(Long id, String nome) {
		if (events != null) {
			events.publish(new CarteiraAlteradaEvent(id, nome));
		}
	}
}
