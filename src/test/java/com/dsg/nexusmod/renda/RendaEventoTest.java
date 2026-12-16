package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.HostEnvironment;
import com.dsg.nexusmod.osgi.PluginInstallService;
import com.dsg.nexusmod.osgi.PluginScope;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.Session;
import com.dsg.nexusmod.osgi.SimplePluginScope;
import com.dsg.nexusmod.ui.SettingsService;
import com.dsg.nexusmod.updates.DisabledPluginUpdateService;
import com.dsg.nexusmod.updates.PluginUpdateService;
import com.dsg.ui.HostEventBus;

class RendaEventoTest {

	@Test
	void configuraEventBusNoEscopoDoPluginEPublicaEvento() {
		HostEventBus bus = new HostEventBus();
		SimplePluginScope scope = new SimplePluginScope("plugin-renda");
		PluginServices services = new PluginServices() {
			@Override
			public SettingsService settings() {
				return null;
			}

			@Override
			public PluginInstallService install() {
				return null;
			}

			@Override
			public HostEnvironment environment() {
				return null;
			}

			@Override
			public EventBus events() {
				return bus;
			}

			@Override
			public PluginUpdateService updates() {
				return new DisabledPluginUpdateService();
			}

			@Override
			public PluginScope scope() {
				return scope;
			}

			@Override
			@Deprecated
			public Session session() {
				return null;
			}
		};
		new RendaActivator.OsgiPluginImpl().configure(services);
		EventBus scopedBus = scope.session().get("renda.eventBus", EventBus.class).orElse(null);
		assertNotNull(scopedBus);

		AtomicReference<CarteiraAlteradaEvent> received = new AtomicReference<>();
		bus.subscribe(CarteiraAlteradaEvent.class, received::set);

		scopedBus.publish(new CarteiraAlteradaEvent(42L, "Carteira Teste"));

		assertEquals(new CarteiraAlteradaEvent(42L, "Carteira Teste"), received.get());
	}
}
