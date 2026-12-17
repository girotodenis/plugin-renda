package com.dsg.nexusmod.renda.application;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import com.dsg.nexusmod.telemetry.Gauge;
import com.dsg.nexusmod.telemetry.TelemetryPort;

/**
 * Mantém os gauges de contagem do plugin Renda; operações de negócio usam as
 * anotações {@link com.dsg.nexusmod.telemetry.Telemetria} e
 * {@link com.dsg.nexusmod.telemetry.Auditoria}.
 */
public final class RendaTelemetria implements AutoCloseable {

	public static final String CATEGORIA = "RENDA";

	private final AtomicInteger totalContas = new AtomicInteger();
	private final AtomicInteger totalTransacoes = new AtomicInteger();
	private final AtomicInteger totalInvestimentos = new AtomicInteger();
	private final List<Gauge> gauges;
	private final AtomicBoolean closed = new AtomicBoolean();

	public RendaTelemetria(TelemetryPort port) {
		TelemetryPort efetiva = port == null ? TelemetryPort.noop() : port;
		Map<String, String> tags = Map.of("source", "renda");
		this.gauges = List.of(
				efetiva.gauge("contas", totalContas::get, tags),
				efetiva.gauge("transacoes", totalTransacoes::get, tags),
				efetiva.gauge("investimentos", totalInvestimentos::get, tags));
	}

	public static RendaTelemetria noop() {
		return new RendaTelemetria(TelemetryPort.noop());
	}

	public void atualizarContagens(int contas, int transacoes, int investimentos) {
		totalContas.set(Math.max(0, contas));
		totalTransacoes.set(Math.max(0, transacoes));
		totalInvestimentos.set(Math.max(0, investimentos));
	}

	public void contaCriada() {
		totalContas.incrementAndGet();
	}

	public void contaExcluida() {
		totalContas.updateAndGet(valor -> Math.max(0, valor - 1));
	}

	public void transacaoCriada() {
		totalTransacoes.incrementAndGet();
	}

	public void transacaoExcluida() {
		totalTransacoes.updateAndGet(valor -> Math.max(0, valor - 1));
	}

	public void investimentoCriado() {
		totalInvestimentos.incrementAndGet();
	}

	public void investimentoExcluido() {
		totalInvestimentos.updateAndGet(valor -> Math.max(0, valor - 1));
	}

	@Override
	public void close() {
		if (closed.compareAndSet(false, true)) {
			for (Gauge gauge : gauges) {
				try {
					gauge.close();
				} catch (Throwable ignored) {
				}
			}
		}
	}
}
