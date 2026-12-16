package com.dsg.nexusmod.renda.controller;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.renda.model.CarteiraModel;
import com.dsg.nexusmod.renda.view.CadastroCarteiraPanel;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class CadastroCarteiraController implements ControllerContent<CadastroCarteiraPanel> {

	CadastroCarteiraPanel panel;
	CarteiraController pai;
	CarteiraModel model;
	private final PluginServices services;
	private NotificationService notifications;
	private EventBus eventBus;

	@Override
	public CadastroCarteiraPanel getPanel() {
		return panel;
	}

	public CadastroCarteiraController(CarteiraController pai, CarteiraModel model) {
		this(pai, model, null);
	}

	public CadastroCarteiraController(CarteiraController pai, CarteiraModel model, PluginServices services) {
		this.model = model;
		this.pai = pai;
		this.services = services;
	}

	@OnInit
	public void onInit(MenuHost contextApp) {
		bindUi(contextApp);
	}

	@OnChange
	public void onChage(MenuHost contextApp) {
		bindUi(contextApp);
		if (this.panel != null) {
			this.model.removeObserver(this.panel);
		}
		this.panel = new CadastroCarteiraPanel(model);

		this.panel.botaoSalvar.addActionListener(e -> {
			this.panel.salvarCarteira((model) -> {
				if (notifications != null) {
					notifications.addNotification("Salvou com sucesso", TaskNotificationType.INFO);
				}
				boolean isCreate = model.getModel().getId() == null;
				if (isCreate) {
					model.getModel().setRentabilidade("0%");
					model.getModel().setValorInvestido("0");
					model.getModel().setId(Long.valueOf(this.model.getNome().hashCode()));
					pai.model.add(this.model);
				}
				var carteira = model.getModel();
				if (eventBus != null) {
					eventBus.publish(new CarteiraAlteradaEvent(carteira.getId(), carteira.getNome()));
				}
				contextApp.showContent(pai);
			});
		});

		this.panel.botaoLimpar.addActionListener(e -> {
			panel.limparCampos();
			contextApp.showContent(pai);
		});

		this.model.notifyObservers();
	}

	private void bindUi(MenuHost contextApp) {
		if (contextApp instanceof NotificationService service) {
			this.notifications = service;
		}
		if (services != null && services.events() != null) {
			this.eventBus = services.events();
		}
	}

	@OnHide
	public void onHide() {
		if (this.panel != null) {
			this.model.removeObserver(this.panel);
		}
	}
}
