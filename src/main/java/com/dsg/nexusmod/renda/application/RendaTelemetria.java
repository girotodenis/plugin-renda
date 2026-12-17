package com.dsg.nexusmod.renda.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.telemetry.AuditRecord;
import com.dsg.nexusmod.telemetry.Counter;
import com.dsg.nexusmod.telemetry.Gauge;
import com.dsg.nexusmod.telemetry.Outcome;
import com.dsg.nexusmod.telemetry.Severity;
import com.dsg.nexusmod.telemetry.TelemetryPort;
import com.dsg.nexusmod.telemetry.Timer;

public final class RendaTelemetria implements AutoCloseable {

	public static final String CATEGORIA = "RENDA";

	private final TelemetryPort port;
	private final String actorId;
	private final AtomicInteger totalContas = new AtomicInteger();
	private final AtomicInteger totalTransacoes = new AtomicInteger();
	private final AtomicInteger totalInvestimentos = new AtomicInteger();
	private final List<Gauge> gauges;
	private final AtomicBoolean closed = new AtomicBoolean();

	public RendaTelemetria(TelemetryPort port, String actorId) {
		this.port = port == null ? TelemetryPort.noop() : port;
		this.actorId = actorId == null || actorId.isBlank() ? "renda-plugin" : actorId;
		Map<String, String> tags = Map.of("source", "renda");
		this.gauges = List.of(
				this.port.gauge("contas", totalContas::get, tags),
				this.port.gauge("transacoes", totalTransacoes::get, tags),
				this.port.gauge("investimentos", totalInvestimentos::get, tags));
	}

	public static RendaTelemetria noop() {
		return new RendaTelemetria(TelemetryPort.noop(), "renda-plugin");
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

	public <T> T medir(String recurso, String operacao, Supplier<T> trabalho) {
		Timer timer = port.timer(recurso + ".operacao", Map.of("operation", operacao));
		Counter sucesso = port.counter(recurso + ".operacoes",
				Map.of("operation", operacao, "result", "success"));
		Counter falha = port.counter(recurso + ".operacoes",
				Map.of("operation", operacao, "result", "failure"));
		long inicio = System.nanoTime();
		try {
			T resultado = trabalho.get();
			sucesso.increment();
			return resultado;
		} catch (RuntimeException | Error e) {
			falha.increment();
			throw e;
		} finally {
			timer.record(System.nanoTime() - inicio);
		}
	}

	public void medirAcao(String recurso, String operacao, Runnable trabalho) {
		medir(recurso, operacao, () -> {
			trabalho.run();
			return null;
		});
	}

	public void auditSucesso(String acao, String alvoTipo, Object alvoId, String mensagem,
			Map<String, ?> metadados) {
		auditar(acao, alvoTipo, alvoId, Outcome.SUCCESS, Severity.INFO, mensagem, toJson(metadados));
	}

	public void auditFalha(String acao, String alvoTipo, Object alvoId, String mensagem, Throwable erro) {
		Map<String, Object> metadados = new LinkedHashMap<>();
		metadados.put("erroTipo", erro == null ? "" : erro.getClass().getSimpleName());
		String erroMensagem = erro == null || erro.getMessage() == null ? "" : erro.getMessage();
		if (erroMensagem.length() > 300) {
			erroMensagem = erroMensagem.substring(0, 300);
		}
		metadados.put("erroMensagem", erroMensagem);
		boolean negado = erro instanceof RegraNegocioException;
		auditar(acao, alvoTipo, alvoId, negado ? Outcome.DENIED : Outcome.FAILURE,
				negado ? Severity.WARN : Severity.ERROR, mensagem, toJson(metadados));
	}

	private void auditar(String acao, String alvoTipo, Object alvoId, Outcome outcome, Severity severity,
			String mensagem, JsonObject metadata) {
		try {
			AuditRecord record = new AuditRecord(System.currentTimeMillis(), "", "plugin", actorId, CATEGORIA,
					acao, alvoTipo == null ? "" : alvoTipo, alvoId == null ? "" : String.valueOf(alvoId),
					outcome, severity, "", "", mensagem == null ? "" : mensagem, metadata,
					AuditRecord.CURRENT_SCHEMA_VERSION);
			port.audit(record);
		} catch (Throwable ignored) {
			// Telemetria nunca deve interferir na operação de negócio.
		}
	}

	private static JsonObject toJson(Map<String, ?> metadados) {
		if (metadados == null || metadados.isEmpty()) {
			return JsonObject.empty();
		}
		JsonObject.Builder builder = JsonObject.builder();
		for (Map.Entry<String, ?> entry : metadados.entrySet()) {
			String key = entry.getKey();
			Object value = entry.getValue();
			if (key == null || value == null) {
				continue;
			}
			if (value instanceof String texto) {
				builder.put(key, texto);
			} else if (value instanceof Boolean bool) {
				builder.put(key, bool.booleanValue());
			} else if (value instanceof BigDecimal decimal) {
				builder.put(key, decimal);
			} else if (value instanceof Number numero) {
				double valor = numero.doubleValue();
				if (Double.isFinite(valor)) {
					builder.put(key, BigDecimal.valueOf(valor));
				}
			} else if (value instanceof Enum<?> enumValue) {
				builder.put(key, enumValue.name());
			} else if (value instanceof LocalDate data) {
				builder.put(key, data.toString());
			} else {
				builder.put(key, String.valueOf(value));
			}
		}
		return builder.build();
	}

	@Override
	public void close() {
		if (closed.compareAndSet(false, true)) {
			gauges.forEach(gauge -> {
				try {
					gauge.close();
				} catch (Throwable ignored) {
				}
			});
		}
	}
}
