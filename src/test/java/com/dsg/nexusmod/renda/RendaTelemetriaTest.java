package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.renda.application.RendaTelemetria;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.telemetry.AuditRecord;
import com.dsg.nexusmod.telemetry.Counter;
import com.dsg.nexusmod.telemetry.Gauge;
import com.dsg.nexusmod.telemetry.Outcome;
import com.dsg.nexusmod.telemetry.Severity;
import com.dsg.nexusmod.telemetry.TelemetryPort;
import com.dsg.nexusmod.telemetry.Timer;

class RendaTelemetriaTest {

	@Test
	void medeSucessoERegistraAuditoriaDetalhada() {
		FakePort port = new FakePort();
		RendaTelemetria telemetria = new RendaTelemetria(port, "renda-plugin");

		String resultado = telemetria.medir("conta", "salvar", () -> "ok");
		assertEquals("ok", resultado);

		assertEquals(1, port.getCounter("conta.operacoes", Map.of("operation", "salvar", "result", "success")).value);
		assertEquals(0, port.getCounter("conta.operacoes", Map.of("operation", "salvar", "result", "failure")).value);
		assertEquals(1, port.getTimer("conta.operacao", Map.of("operation", "salvar")).count);

		telemetria.auditSucesso("CONTA_CRIAR", "conta", 7L, "Conta criada: Nubank",
				Map.of("saldoInicial", new BigDecimal("10.00")));

		AuditRecord record = port.audits.get(0);
		assertEquals("RENDA", record.category());
		assertEquals("CONTA_CRIAR", record.action());
		assertEquals("conta", record.targetType());
		assertEquals("7", record.targetId());
		assertEquals(Outcome.SUCCESS, record.outcome());
		assertEquals(Severity.INFO, record.severity());
		assertEquals(0, new BigDecimal("10.00")
				.compareTo(record.metadata().getNumber("saldoInicial").orElseThrow()));
	}

	@Test
	void falhaDeRegraNegocioAuditaComoDeniedEMantemGauges() {
		FakePort port = new FakePort();
		RendaTelemetria telemetria = new RendaTelemetria(port, "renda-plugin");
		assertEquals(3, port.gauges.size());

		assertThrows(RegraNegocioException.class, () -> telemetria.medir("conta", "salvar", () -> {
			throw new RegraNegocioException("Já existe uma instituição chamada 'Nubank'");
		}));
		telemetria.auditFalha("CONTA_CRIAR", "conta", 7L, "Falha ao salvar conta",
				new RegraNegocioException("Já existe uma instituição chamada 'Nubank'"));

		assertEquals(1, port.getCounter("conta.operacoes", Map.of("operation", "salvar", "result", "failure")).value);
		assertEquals(1, port.getTimer("conta.operacao", Map.of("operation", "salvar")).count);
		AuditRecord record = port.audits.get(0);
		assertEquals(Outcome.DENIED, record.outcome());
		assertEquals(Severity.WARN, record.severity());
		assertEquals("RegraNegocioException", record.metadata().getString("erroTipo").orElseThrow());

		telemetria.atualizarContagens(2, 5, 1);
		assertEquals(2, port.gauges.get("contas").value());
		telemetria.contaCriada();
		assertEquals(3, port.gauges.get("contas").value());
		telemetria.contaExcluida();
		assertEquals(2, port.gauges.get("contas").value());
		telemetria.close();
		assertTrue(port.gauges.values().stream().allMatch(FakeGauge::isClosed));
	}

	private static final class FakePort implements TelemetryPort {
		private final List<AuditRecord> audits = new ArrayList<>();
		private final Map<String, FakeCounter> counters = new LinkedHashMap<>();
		private final Map<String, FakeTimer> timers = new LinkedHashMap<>();
		private final Map<String, FakeGauge> gauges = new LinkedHashMap<>();

		@Override
		public void audit(AuditRecord record) {
			audits.add(record);
		}

		@Override
		public Counter counter(String name, Map<String, String> tags) {
			return counters.computeIfAbsent(key(name, tags), k -> new FakeCounter());
		}

		@Override
		public Gauge gauge(String name, Supplier<Number> supplier, Map<String, String> tags) {
			FakeGauge gauge = new FakeGauge(supplier);
			gauges.put(name, gauge);
			return gauge;
		}

		@Override
		public Timer timer(String name, Map<String, String> tags) {
			return timers.computeIfAbsent(key(name, tags), k -> new FakeTimer());
		}

		FakeCounter getCounter(String name, Map<String, String> tags) {
			return counters.getOrDefault(key(name, tags), new FakeCounter());
		}

		FakeTimer getTimer(String name, Map<String, String> tags) {
			return timers.getOrDefault(key(name, tags), new FakeTimer());
		}

		private static String key(String name, Map<String, String> tags) {
			return name + new TreeMap<>(tags == null ? Map.of() : tags);
		}
	}

	private static final class FakeCounter implements Counter {
		private double value;

		@Override
		public void increment() {
			value++;
		}

		@Override
		public void add(double delta) {
			if (Double.isFinite(delta) && delta >= 0) {
				value += delta;
			}
		}
	}

	private static final class FakeTimer implements Timer {
		private long count;
		private long totalNanos;

		@Override
		public void record(Duration duration) {
			if (duration != null && !duration.isNegative()) {
				count++;
				totalNanos += duration.toNanos();
			}
		}
	}

	private static final class FakeGauge implements Gauge {
		private final Supplier<Number> supplier;
		private boolean closed;

		FakeGauge(Supplier<Number> supplier) {
			this.supplier = supplier;
		}

		Number value() {
			return supplier.get();
		}

		boolean isClosed() {
			return closed;
		}

		@Override
		public void close() {
			closed = true;
		}
	}
}
