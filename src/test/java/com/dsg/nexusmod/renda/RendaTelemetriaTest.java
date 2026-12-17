package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.database.DatabaseSession;
import com.dsg.nexusmod.database.SessionFactory;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.renda.application.ContaOperacoes;
import com.dsg.nexusmod.renda.application.ContaService;
import com.dsg.nexusmod.renda.application.InvestimentoOperacoes;
import com.dsg.nexusmod.renda.application.InvestimentoService;
import com.dsg.nexusmod.renda.application.RendaTelemetria;
import com.dsg.nexusmod.renda.application.TransacaoOperacoes;
import com.dsg.nexusmod.renda.application.TransacaoService;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;
import com.dsg.nexusmod.renda.infrastructure.SqliteContaRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteInvestimentoRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteTransacaoRepository;
import com.dsg.nexusmod.telemetry.AuditRecord;
import com.dsg.nexusmod.telemetry.Counter;
import com.dsg.nexusmod.telemetry.Gauge;
import com.dsg.nexusmod.telemetry.Outcome;
import com.dsg.nexusmod.telemetry.Severity;
import com.dsg.nexusmod.telemetry.TelemetriaAspecto;
import com.dsg.nexusmod.telemetry.TelemetryPort;
import com.dsg.nexusmod.telemetry.Timer;

class RendaTelemetriaTest {

	@TempDir
	Path tempDir;

	private SessionFactory factory;
	private FakePort port;
	private RendaTelemetria gauges;
	private SqliteContaRepository contaRepository;
	private SqliteTransacaoRepository transacaoRepository;
	private SqliteInvestimentoRepository investimentoRepository;

	@BeforeEach
	void abrirBanco() {
		factory = new SessionFactory(tempDir);
		DatabaseSession session = (DatabaseSession) factory.openSession();
		contaRepository = new SqliteContaRepository(session);
		transacaoRepository = new SqliteTransacaoRepository(session);
		investimentoRepository = new SqliteInvestimentoRepository(session);
		port = new FakePort();
		gauges = new RendaTelemetria(port);
	}

	@AfterEach
	void fecharBanco() {
		gauges.close();
		if (factory != null) {
			factory.close();
		}
	}

	@Test
	void anotacoesProduzemMetricasEAuditoriaComEntradaEResultado() {
		ContaOperacoes contas = port.envolver(ContaOperacoes.class,
				new ContaService(contaRepository, transacaoRepository, investimentoRepository, gauges),
				RendaTelemetria.CATEGORIA);

		Conta conta = contas.salvar(new Conta(null, "Nubank", new BigDecimal("100.00"), null));
		assertNotNull(conta.id());
		assertEquals(1, port.getGauge("contas").value());

		AuditRecord record = port.audits.get(0);
		assertEquals("RENDA", record.category());
		assertEquals("salvarConta", record.action());
		assertEquals("conta", record.targetType());
		assertEquals(String.valueOf(conta.id()), record.targetId());
		assertEquals(Outcome.SUCCESS, record.outcome());
		JsonObject entrada = record.metadata().getObject("conta").orElseThrow();
		assertEquals("Nubank", entrada.getString("nome").orElseThrow());
		JsonObject resultado = record.metadata().getObject(TelemetriaAspecto.METADATA_RESULTADO).orElseThrow();
		assertEquals(String.valueOf(conta.id()), resultado.getNumber("id").orElseThrow().toString());
		assertEquals(1, port.getCounter("conta.operacoes",
				Map.of("operation", "salvar", "result", "success")).value);
		assertEquals(1, port.getTimer("conta.operacao", Map.of("operation", "salvar")).count);

		assertThrows(RegraNegocioException.class,
				() -> contas.salvar(new Conta(null, "Nubank", BigDecimal.ONE, null)));
		AuditRecord falha = port.audits.get(1);
		assertEquals("salvarConta", falha.action());
		assertEquals(Outcome.FAILURE, falha.outcome());
		assertEquals(Severity.ERROR, falha.severity());
		assertEquals("RegraNegocioException", falha.metadata().getString("erroTipo").orElseThrow());
		assertEquals(1, port.getCounter("conta.operacoes",
				Map.of("operation", "salvar", "result", "failure")).value);
	}

	@Test
	void investimentoETransacaoUsamOperacaoPadraoEIdDoInput() {
		ContaOperacoes contas = port.envolver(ContaOperacoes.class,
				new ContaService(contaRepository, transacaoRepository, investimentoRepository, gauges),
				RendaTelemetria.CATEGORIA);
		TransacaoOperacoes transacoes = port.envolver(TransacaoOperacoes.class,
				new TransacaoService(transacaoRepository, contaRepository, gauges),
				RendaTelemetria.CATEGORIA);
		InvestimentoOperacoes investimentos = port.envolver(InvestimentoOperacoes.class,
				new InvestimentoService(investimentoRepository, contaRepository, gauges),
				RendaTelemetria.CATEGORIA);

		Conta conta = contas.salvar(new Conta(null, "Carteira", new BigDecimal("500.00"), null));
		Transacao transacao = transacoes.salvar(new Transacao(null, TipoTransacao.ENTRADA,
				new BigDecimal("50.00"), LocalDate.of(2026, 6, 1), "Bônus", "Salário", conta.id(), null));
		assertNotNull(transacao.id());
		Investimento investimento = investimentos.salvar(new Investimento(null, "CDB", conta.id(),
				conta.nome(), new BigDecimal("200.00"), LocalDate.of(2026, 6, 1)));
		assertNotNull(investimento.id());

		investimentos.atualizarValor(investimento.id(), new BigDecimal("250.00"));
		AuditRecord atualizacao = port.audits.get(port.audits.size() - 1);
		assertEquals("atualizarValorInvestimento", atualizacao.action());
		assertEquals(String.valueOf(investimento.id()), atualizacao.targetId());
		assertEquals(0, new BigDecimal("250.00")
				.compareTo(atualizacao.metadata().getNumber("valorAtual").orElseThrow()));
		assertEquals("50.00", transacao.valor().setScale(2).toPlainString());
		assertEquals(1, port.getTimer("investimento.operacao", Map.of("operation", "salvar")).count);
		assertEquals(1, port.getTimer("investimento.operacao", Map.of("operation", "atualizar_valor")).count);
		assertEquals(1, port.getTimer("transacao.operacao", Map.of("operation", "salvar")).count);
		assertEquals(1, port.getGauge("investimentos").value());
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

		FakeGauge getGauge(String name) {
			return gauges.getOrDefault(name, new FakeGauge(() -> 0));
		}

		private static String key(String name, Map<String, String> tags) {
			return name + "|" + new TreeMap<>(tags == null ? Map.of() : tags);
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

		@Override
		public void record(Duration duration) {
			if (duration != null && !duration.isNegative()) {
				count++;
			}
		}
	}

	private static final class FakeGauge implements Gauge {
		private final Supplier<Number> supplier;

		FakeGauge(Supplier<Number> supplier) {
			this.supplier = supplier;
		}

		int value() {
			return supplier.get().intValue();
		}

		@Override
		public void close() {
		}
	}
}
