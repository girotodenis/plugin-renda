package com.dsg.nexusmod.renda.application;

import java.time.YearMonth;

import com.dsg.nexusmod.renda.domain.ResumoFinanceiro;

/**
 * Contrato instrumentado das consultas do dashboard.
 */
public interface DashboardOperacoes {

	ResumoFinanceiro resumo(YearMonth mesReferencia);
}
