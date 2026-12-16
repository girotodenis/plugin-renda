package com.dsg.nexusmod.renda;

import javax.swing.UIManager;

import org.pf4j.Extension;
import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.MenuItem;
import com.dsg.nexusmod.osgi.OsgiPlugin;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginServicesAware;
import com.dsg.nexusmod.renda.controller.CarteiraController;
import com.dsg.nexusmod.ui.ItemMenu;

public class RendaActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(RendaActivator.class);

	public RendaActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Extension
	public static class OsgiPluginImpl implements OsgiPlugin {
		@Override
		public void configure(PluginServices services) {
			// Estado compartilhado do plugin fica no PluginScope do host.
			services.scope().session().put("renda.eventBus", services.events());
			log.debug("Plugin Renda configurado");
		}
	}

	@Extension
	public static class ItemMenuImpl implements ItemMenu, PluginServicesAware {

		private PluginServices services;

		@Override
		public void bindServices(PluginServices services) {
			this.services = services;
		}

		@Override
		public void addItemMenu(MenuHost root, com.dsg.nexusmod.osgi.Plugin plugin) {
			root.addMenuItem(MenuItem.builder()
					.text("Carteira")
					.group("Meu Dinenhiro")
					.order(1)
					.icon(UIManager.getIcon("FileChooser.detailsViewIcon"))
					.controller(() -> new CarteiraController(services))
					.build());
		}
	}
}
