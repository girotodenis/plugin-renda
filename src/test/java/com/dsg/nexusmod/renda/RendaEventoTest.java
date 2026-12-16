package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.osgi.CoreResourses;
import com.dsg.ui.HostEventBus;

class RendaEventoTest {

	@Test
	void publicaEventoDeCarteiraAlteradaNoEventBusDoHost() {
		HostEventBus bus = new HostEventBus();
		new RendaActivator.OsgiPluginImpl()
				.load(new CoreResourses(null, null, null, null, null, null, bus));
		AtomicReference<CarteiraAlteradaEvent> received = new AtomicReference<>();
		bus.subscribe(CarteiraAlteradaEvent.class, received::set);

		RendaActivator.publicarEvento(new CarteiraAlteradaEvent(42L, "Carteira Teste"));

		assertEquals(new CarteiraAlteradaEvent(42L, "Carteira Teste"), received.get());
	}
}
