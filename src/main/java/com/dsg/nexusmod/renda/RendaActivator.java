package com.dsg.nexusmod.renda;

import java.util.List;
import java.util.Map;

import org.pf4j.Extension;
import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.renda.application.ContaService;
import com.dsg.nexusmod.renda.application.DashboardService;
import com.dsg.nexusmod.renda.application.InvestimentoService;
import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.renda.application.RendaTelemetria;
import com.dsg.nexusmod.renda.application.TransacaoService;
import com.dsg.nexusmod.renda.infrastructure.SqliteContaRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteInvestimentoRepository;
import com.dsg.nexusmod.renda.infrastructure.SqliteTransacaoRepository;
import com.dsg.nexusmod.renda.presentation.controller.CarteiraController;
import com.dsg.nexusmod.renda.presentation.controller.DashboardController;
import com.dsg.nexusmod.renda.presentation.controller.ExtratoController;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.ScreenProvider;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class RendaActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(RendaActivator.class);

	public RendaActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Extension
	public static class RendaExtension implements ScreenProvider {

		@Inject
		private PluginServices services;

		private RendaServices renda;
		private RendaTelemetria telemetria;
		private String pluginId;

		@OnInit
		void onInit() {
			services.scope().session().put("renda.eventBus", services.events());
			pluginId = services.scope().session().pluginId();
			UnitOfWork unitOfWork = services.unitOfWork();
			SqliteContaRepository contaRepository = new SqliteContaRepository(unitOfWork);
			SqliteTransacaoRepository transacaoRepository = new SqliteTransacaoRepository(unitOfWork);
			SqliteInvestimentoRepository investimentoRepository = new SqliteInvestimentoRepository(unitOfWork);
			telemetria = new RendaTelemetria(services.telemetry(), pluginId);
			ContaService contas = new ContaService(contaRepository, transacaoRepository, investimentoRepository,
					telemetria);
			TransacaoService transacoes = new TransacaoService(transacaoRepository, contaRepository, telemetria);
			InvestimentoService investimentos = new InvestimentoService(investimentoRepository, contaRepository,
					telemetria);
			DashboardService dashboard = new DashboardService(contaRepository, transacaoRepository,
					investimentoRepository, telemetria);
			renda = new RendaServices(contas, transacoes, investimentos, dashboard, services.events());

			int totalContas = contas.listar().size();
			int totalTransacoes = transacoes.listarTodas().size();
			int totalInvestimentos = investimentos.listar().size();
			telemetria.atualizarContagens(totalContas, totalTransacoes, totalInvestimentos);
			telemetria.auditSucesso("INICIAR", "plugin", pluginId, "Plugin Renda inicializado",
					Map.of("contas", totalContas, "transacoes", totalTransacoes,
							"investimentos", totalInvestimentos));
			log.debug("Plugin Renda configurado");
		}

		@OnDispose
		void onDispose() {
			if (telemetria != null) {
				telemetria.auditSucesso("ENCERRAR", "plugin", pluginId, "Plugin Renda encerrado", Map.of());
				telemetria.close();
				telemetria = null;
			}
			renda = null;
		}

		@Override
		public List<ScreenDefinition> screens() {
			if (renda == null) {
				throw new IllegalStateException("Plugin Renda ainda não inicializado");
			}
			return List.of(
					ScreenDefinition.builder()
							.id("renda.dashboard")
							.title("Início")
							.group("Meu Dinheiro")
							.order(1)
							.iconDescription("FileChooser.homeFolderIcon")
							.factory(() -> new DashboardController(renda))
							.build(),
					ScreenDefinition.builder()
							.id("renda.extrato")
							.title("Extrato")
							.group("Meu Dinheiro")
							.order(2)
							.iconDescription("FileChooser.listViewIcon")
							.factory(() -> new ExtratoController(renda))
							.build(),
					ScreenDefinition.builder()
							.id("renda.carteira")
							.title("Carteira e Bancos")
							.group("Meu Dinheiro")
							.order(3)
							.iconDescription("FileChooser.detailsViewIcon")
							.factory(() -> new CarteiraController(renda))
							.build());
		}
	}
}
