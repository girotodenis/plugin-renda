package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.di.ApplicationComposer;
import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.AppSettingsRepository;
import com.dsg.nexusmod.osgi.HostEnvironment;
import com.dsg.nexusmod.osgi.PluginInstallService;
import com.dsg.nexusmod.osgi.PluginScope;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSettingsRepository;
import com.dsg.nexusmod.osgi.SimplePluginScope;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.SettingsService;
import com.dsg.nexusmod.updates.DisabledPluginUpdateService;
import com.dsg.nexusmod.updates.PluginUpdateService;
import com.dsg.ui.HostEventBus;
import com.dsg.ui.contract.UiAdapters;
import com.dsg.ui.lifecycle.LifecycleDispatcher;

class RendaActivatorTest {

	@Test
	void extensaoRegistraTelasEventBusEPaineisInicializaveis() {
		HostEventBus bus = new HostEventBus();
		SimplePluginScope scope = new SimplePluginScope("plugin-renda");
		TestServices services = new TestServices(bus, scope);
		RendaActivator.RendaExtension extension = new RendaActivator.RendaExtension();
		new ApplicationComposer().configureExtension(extension, services);

		EventBus scopedBus = scope.session().get("renda.eventBus", EventBus.class).orElse(null);
		assertNotNull(scopedBus);

		List<ScreenDefinition> screens = extension.screens();
		assertEquals(List.of("renda.dashboard", "renda.extrato", "renda.carteira"),
				screens.stream().map(ScreenDefinition::id).toList());
		assertEquals(3, screens.size());
		assertTrue(screens.stream().allMatch(screen -> "Meu Dinheiro".equals(screen.group())));
		MenuHost host = new MenuHost() {
		};
		LifecycleDispatcher lifecycle = new LifecycleDispatcher();
		for (ScreenDefinition screen : screens) {
			Object controller = screen.create();
			assertNotNull(controller);
			assertNotNull(UiAdapters.view(controller));
			lifecycle.init(controller, host);
			lifecycle.change(controller, host);
		}

		AtomicReference<CarteiraAlteradaEvent> received = new AtomicReference<>();
		bus.subscribe(CarteiraAlteradaEvent.class, received::set);
		scopedBus.publish(new CarteiraAlteradaEvent(42L, "Carteira Teste"));
		assertEquals(new CarteiraAlteradaEvent(42L, "Carteira Teste"), received.get());
	}

	private static final class TestServices implements PluginServices {
		private final EventBus events;
		private final PluginScope scope;

		TestServices(EventBus events, PluginScope scope) {
			this.events = events;
			this.scope = scope;
		}

		@Override
		public PluginSettingsRepository pluginSettings() {
			return new PluginSettingsRepository() {
				@Override
				public String get(String pluginId, String key, String defaultValue) {
					return defaultValue;
				}

				@Override
				public void set(String pluginId, String key, String value) {
				}

				@Override
				public Map<String, String> getAll(String pluginId) {
					return Map.of();
				}
			};
		}

		@Override
		public AppSettingsRepository appSettings() {
			return new AppSettingsRepository() {
				@Override
				public String get(String key, String defaultValue) {
					return defaultValue;
				}

				@Override
				public Optional<String> find(String key) {
					return Optional.empty();
				}

				@Override
				public void set(String key, String value) {
				}
			};
		}

		@Override
		public UnitOfWork unitOfWork() {
			return new UnitOfWork() {
				@Override
				public void begin() {
				}

				@Override
				public void commit() {
				}

				@Override
				public void rollback() {
				}

				@Override
				public int update(String sql, Object... params) {
					return 0;
				}

				@Override
				public <T> List<T> queryRows(String sql, RowMapper<T> mapper, Object... params) {
					return List.of();
				}
			};
		}

		@Override
		public SettingsService settings() {
			return new SettingsService() {
				@Override
				public String get(String pluginId, String key, String defaultValue) {
					return defaultValue;
				}

				@Override
				public void set(String pluginId, String key, String value) {
				}

				@Override
				public Map<String, String> getAll(String pluginId) {
					return Map.of();
				}

				@Override
				public void register(com.dsg.nexusmod.ui.SettingsContributor contributor) {
				}

				@Override
				public List<com.dsg.nexusmod.ui.SettingsContributor> getContributors() {
					return List.of();
				}
			};
		}

		@Override
		public PluginInstallService install() {
			return new PluginInstallService() {
				@Override
				public com.dsg.nexusmod.osgi.PluginInspection inspect(java.nio.file.Path jarPath) {
					return null;
				}

				@Override
				public com.dsg.nexusmod.osgi.PluginInstallResult install(java.nio.file.Path jarPath,
						com.dsg.nexusmod.osgi.PluginInstallOptions options) {
					return null;
				}

				@Override
				public com.dsg.nexusmod.osgi.PluginUninstallResult uninstall(String pluginId) {
					return null;
				}
			};
		}

		@Override
		public HostEnvironment environment() {
			return HostEnvironment.resolve();
		}

		@Override
		public EventBus events() {
			return events;
		}

		@Override
		public PluginUpdateService updates() {
			return new DisabledPluginUpdateService();
		}

		@Override
		public PluginScope scope() {
			return scope;
		}
	}
}
