package com.dsg.nexusmod.renda.presentation.controller;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.renda.application.CarteiraService;
import com.dsg.nexusmod.renda.presentation.model.CarteiraModel;
import com.dsg.nexusmod.renda.presentation.view.CadastroCarteiraPanel;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class CadastroCarteiraController implements ControllerContent<CadastroCarteiraPanel> {

	CadastroCarteiraPanel panel;
	CarteiraController pai;
	CarteiraModel model;
	private final CarteiraService service;
	private final PluginServices services;
	private NotificationService notifications;
	private EventBus eventBus;

	@Override
	public CadastroCarteiraPanel getPanel() {
		return panel;
	}

	public CadastroCarteiraController(CarteiraController pai, CarteiraModel model) {
		this(pai, model, null, null);
	}

	public CadastroCarteiraController(CarteiraController pai, CarteiraModel model, CarteiraService service,
			PluginServices services) {
		this.model = model;
		this.pai = pai;
		this.service = service;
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
				}
				var carteira = model.getModel();
				if (service != null) {
					service.salvar(carteira);
				} else if (carteira.getId() == null) {
					carteira.setId((long) this.model.getNome().hashCode());
				}
				if (isCreate) {
					pai.model.add(this.model);
				}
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
		if (contextApp instanceof NotificationService notificationService) {
			this.notifications = notificationService;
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
