package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.database.DatabaseSession;
import com.dsg.nexusmod.database.SessionFactory;
import com.dsg.nexusmod.renda.application.ContaService;
import com.dsg.nexusmod.renda.application.DashboardService;
import com.dsg.nexusmod.renda.application.InvestimentoService;
import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.renda.application.TransacaoService;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.RegraNegocioException;
import com.dsg.nexusmod.renda.domain.ResumoFinanceiro;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;
import com.dsg.nexusmod.renda.infrastructure.SqliteContaRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteInvestimentoRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteTransacaoRepository;

class FinancasIntegracaoTest {

	@TempDir
	Path tempDir;

	private SessionFactory factory;
	private RendaServices services;

	@BeforeEach
	void abrirBanco() {
		factory = new SessionFactory(tempDir);
		DatabaseSession session = (DatabaseSession) factory.openSession();
		SqliteContaRepository contaRepository = new SqliteContaRepository(session);
		SqliteTransacaoRepository transacaoRepository = new SqliteTransacaoRepository(session);
		SqliteInvestimentoRepository investimentoRepository = new SqliteInvestimentoRepository(session);
		services = new RendaServices(
				new ContaService(contaRepository, transacaoRepository, investimentoRepository),
				new TransacaoService(transacaoRepository, contaRepository),
				new InvestimentoService(investimentoRepository, contaRepository),
				new DashboardService(contaRepository, transacaoRepository, investimentoRepository),
				null);
	}

	@AfterEach
	void fecharBanco() {
		if (factory != null) {
			factory.close();
		}
	}

	@Test
	void registraContaEAtualizaSaldoComEntradasESaidas() {
		Conta nubank = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("1000.00"), null));
		assertNotNull(nubank.id());
		assertEquals(0, new BigDecimal("1000.00").compareTo(nubank.saldoAtual()));

		services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, new BigDecimal("500.50"),
				LocalDate.of(2026, 6, 5), "Salário", "Salário", nubank.id(), null));
		services.transacoes().salvar(new Transacao(null, TipoTransacao.SAIDA, new BigDecimal("200.25"),
				LocalDate.of(2026, 6, 10), "Mercado", "Alimentação", nubank.id(), null));

		Conta atualizada = services.contas().buscar(nubank.id()).orElseThrow();
		assertEquals(0, new BigDecimal("1300.25").compareTo(atualizada.saldoAtual()));

		List<Transacao> todas = services.transacoes().listar(YearMonth.of(2026, 6), null, null);
		assertEquals(2, todas.size());
		assertEquals(LocalDate.of(2026, 6, 10), todas.get(0).data());
		assertEquals(0, new BigDecimal("200.25").compareTo(todas.get(0).valor()));

		assertEquals(1, services.transacoes().listar(YearMonth.of(2026, 6), TipoTransacao.ENTRADA, null).size());
		assertEquals(2, services.transacoes().listar(YearMonth.of(2026, 6), null, nubank.id()).size());
		assertTrue(services.transacoes().listar(YearMonth.of(2026, 5), null, null).isEmpty());
	}

	@Test
	void editaNomeESaldoInicialDaConta() {
		Conta conta = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("100.00"), null));
		Conta editada = services.contas().salvar(new Conta(conta.id(), "Nubank Conta", new BigDecimal("250.00"),
				null));
		assertEquals(conta.id(), editada.id());
		assertEquals("Nubank Conta", editada.nome());
		assertEquals(0, new BigDecimal("250.00").compareTo(editada.saldoAtual()));
	}

	@Test
	void editarTransacaoRecalculaSaldoDaConta() {
		Conta conta = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("100.00"), null));
		Transacao transacao = services.transacoes().salvar(new Transacao(null, TipoTransacao.SAIDA,
				new BigDecimal("30.00"), LocalDate.of(2026, 6, 1), "Compra", "Outros", conta.id(), null));
		assertEquals(0, new BigDecimal("70.00").compareTo(services.contas().buscar(conta.id()).orElseThrow().saldoAtual()));

		services.transacoes().salvar(new Transacao(transacao.id(), TipoTransacao.ENTRADA, new BigDecimal("50.00"),
				LocalDate.of(2026, 6, 2), "Reembolso", "Outros", conta.id(), null));
		assertEquals(0, new BigDecimal("150.00").compareTo(services.contas().buscar(conta.id()).orElseThrow().saldoAtual()));
		assertEquals(1, services.transacoes().listarTodas().size());
	}

	@Test
	void mantemPrecisaoDecimalEmCentavos() {
		Conta conta = services.contas().salvar(new Conta(null, "Carteira", new BigDecimal("0.10"), null));
		services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, new BigDecimal("0.20"),
				LocalDate.of(2026, 6, 1), "", "", conta.id(), null));
		assertEquals(0, new BigDecimal("0.30").compareTo(services.contas().buscar(conta.id()).orElseThrow().saldoAtual()));
	}

	@Test
	void dashboardConsolidaSaldosInvestimentosEMes() {
		Conta nubank = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("1000.00"), null));
		Conta xp = services.contas().salvar(new Conta(null, "XP", new BigDecimal("500.00"), null));

		services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, new BigDecimal("2000.00"),
				LocalDate.of(2026, 6, 1), "Salário", "Salário", nubank.id(), null));
		services.transacoes().salvar(new Transacao(null, TipoTransacao.SAIDA, new BigDecimal("750.50"),
				LocalDate.of(2026, 6, 15), "Aluguel", "Moradia", nubank.id(), null));
		services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, new BigDecimal("100.00"),
				LocalDate.of(2026, 5, 2), "Rendimento", "Investimentos", xp.id(), null));
		services.transacoes().salvar(new Transacao(null, TipoTransacao.SAIDA, new BigDecimal("50.00"),
				LocalDate.of(2026, 5, 20), "Lazer", "Lazer", xp.id(), null));

		services.investimentos().salvar(new Investimento(null, "CDB", nubank.id(), null,
				new BigDecimal("3000.00"), LocalDate.of(2026, 6, 1)));
		services.investimentos().salvar(new Investimento(null, "CDB", nubank.id(), null,
				new BigDecimal("1000.00"), LocalDate.of(2026, 6, 1)));
		services.investimentos().salvar(new Investimento(null, "FIIs", xp.id(), null,
				new BigDecimal("5000.00"), LocalDate.of(2026, 6, 1)));

		ResumoFinanceiro resumo = services.dashboard().resumo(YearMonth.of(2026, 6));

		assertEquals(0, new BigDecimal("2799.50").compareTo(resumo.saldoContas()));
		assertEquals(0, new BigDecimal("9000.00").compareTo(resumo.totalInvestido()));
		assertEquals(0, new BigDecimal("11799.50").compareTo(resumo.patrimonioTotal()));
		assertEquals(0, new BigDecimal("2000.00").compareTo(resumo.entradasMes()));
		assertEquals(0, new BigDecimal("750.50").compareTo(resumo.saidasMes()));
		assertEquals(0, new BigDecimal("1249.50").compareTo(resumo.saldoMes()));

		assertEquals(List.of("XP", "Nubank"), resumo.investimentosPorInstituicao().stream()
				.map(FatiaGrafico::rotulo).toList());
		assertEquals(0, new BigDecimal("5000.00")
				.compareTo(resumo.investimentosPorInstituicao().get(0).valor()));
		assertEquals(List.of("FIIs", "CDB"), resumo.investimentosPorAtivo().stream()
				.map(FatiaGrafico::rotulo).toList());

		assertEquals(6, resumo.historicoMensal().size());
		assertEquals(YearMonth.of(2026, 1), resumo.historicoMensal().get(0).mes());
		assertEquals(0, new BigDecimal("2000.00").compareTo(resumo.historicoMensal().get(5).entradas()));
		assertEquals(0, new BigDecimal("750.50").compareTo(resumo.historicoMensal().get(5).saidas()));
		assertEquals(0, new BigDecimal("100.00").compareTo(resumo.historicoMensal().get(4).entradas()));
	}

	@Test
	void atualizarValorDoInvestimentoPreservaRegistro() {
		Conta conta = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("0.00"), null));
		Investimento investimento = services.investimentos().salvar(new Investimento(null, "CDB", conta.id(), null,
				new BigDecimal("1000.00"), LocalDate.of(2026, 1, 10)));
		assertNotNull(investimento.id());

		Investimento atualizado = services.investimentos().atualizarValor(investimento.id(),
				new BigDecimal("1500.50"));

		assertEquals(investimento.id(), atualizado.id());
		assertEquals("CDB", atualizado.ativo());
		assertEquals(0, new BigDecimal("1500.50").compareTo(atualizado.valorAtual()));
		assertEquals(LocalDate.now(), atualizado.atualizadoEm());
		assertEquals(1, services.investimentos().listar().size());
		assertEquals(0, new BigDecimal("1500.50").compareTo(services.dashboard().resumo(YearMonth.now()).totalInvestido()));
	}

	@Test
	void contaComTransacaoOuInvestimentoNaoPodeSerExcluida() {
		Conta conta = services.contas().salvar(new Conta(null, "Nubank", new BigDecimal("100.00"), null));
		Transacao transacao = services.transacoes().salvar(new Transacao(null, TipoTransacao.SAIDA,
				new BigDecimal("10.00"), LocalDate.of(2026, 6, 1), "Teste", "Outros", conta.id(), null));

		RegraNegocioException erroTransacao = assertThrows(RegraNegocioException.class,
				() -> services.contas().excluir(conta.id()));
		assertTrue(erroTransacao.getMessage().contains("transações vinculadas"));

		services.transacoes().excluir(transacao.id());
		Investimento investimento = services.investimentos().salvar(new Investimento(null, "CDB", conta.id(), null,
				new BigDecimal("50.00"), LocalDate.of(2026, 6, 1)));

		RegraNegocioException erroInvestimento = assertThrows(RegraNegocioException.class,
				() -> services.contas().excluir(conta.id()));
		assertTrue(erroInvestimento.getMessage().contains("investimentos vinculados"));

		services.investimentos().excluir(investimento.id());
		services.contas().excluir(conta.id());
		assertTrue(services.contas().listar().isEmpty());
	}

	@Test
	void validaRegrasDeNegocio() {
		assertThrows(RegraNegocioException.class,
				() -> services.contas().salvar(new Conta(null, " ", BigDecimal.ZERO, null)));

		Conta conta = services.contas().salvar(new Conta(null, "Nubank", BigDecimal.ZERO, null));
		assertThrows(RegraNegocioException.class,
				() -> services.contas().salvar(new Conta(null, "nubank", BigDecimal.ONE, null)));

		assertThrows(RegraNegocioException.class,
				() -> services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, BigDecimal.ZERO,
						LocalDate.of(2026, 6, 1), "", "", conta.id(), null)));
		assertThrows(RegraNegocioException.class,
				() -> services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, BigDecimal.ONE,
						LocalDate.of(2026, 6, 1), "", "", null, null)));
		assertThrows(RegraNegocioException.class,
				() -> services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA, BigDecimal.ONE,
						LocalDate.of(2026, 6, 1), "", "", 999L, null)));

		assertThrows(RegraNegocioException.class,
				() -> services.investimentos().salvar(new Investimento(null, "CDB", conta.id(), null,
						new BigDecimal("-1.00"), LocalDate.now())));
		assertThrows(RegraNegocioException.class,
				() -> services.investimentos().salvar(new Investimento(null, "CDB", 999L, null,
						BigDecimal.ONE, LocalDate.now())));

		Transacao salva = services.transacoes().salvar(new Transacao(null, TipoTransacao.ENTRADA,
				new BigDecimal("1.00"), LocalDate.of(2026, 6, 1), null, " ", conta.id(), null));
		assertEquals("", salva.descricao());
		assertEquals("Sem categoria", salva.categoria());
		assertNotNull(salva.id());
		assertNull(services.transacoes().listar(YearMonth.of(2026, 4), null, null).stream().findFirst().orElse(null));
	}
}
