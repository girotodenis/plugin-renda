package com.dsg.nexusmod.renda.presentation.controller;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.model.ModelObserver;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.renda.application.CarteiraService;
import com.dsg.nexusmod.renda.domain.Carteira;
import com.dsg.nexusmod.renda.presentation.model.CarteiraCommand;
import com.dsg.nexusmod.renda.presentation.model.CarteiraModel;
import com.dsg.nexusmod.renda.presentation.model.CarteirasModel;
import com.dsg.nexusmod.renda.presentation.view.TelaCarteiraPanel;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class CarteiraController implements ControllerContent<TelaCarteiraPanel>,
		ModelObserver<Carteira>, CarteiraCommand {

	private TelaCarteiraPanel panel;
	private final CarteiraService service;
	private final PluginServices services;
	CarteirasModel model;
	private MenuHost contextApp;

	public CarteiraController() {
		this(null, null);
	}

	@Inject
	public CarteiraController(CarteiraService service, PluginServices services) {
		this.service = service;
		this.services = services;
	}

	@Override
	public TelaCarteiraPanel getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(MenuHost contextApp) {
		this.contextApp = contextApp;
		model = new CarteirasModel(new ArrayList<>());
		this.panel = new TelaCarteiraPanel(model);

		panel.btnCriarCarteira.addActionListener(e -> contextApp.showContent(new CadastroCarteiraController(this,
				new CarteiraModel(null, "", "", "", "", this, this), service, services)));

		if (service != null) {
			List<CarteiraModel> lista = service.listar().stream()
					.map(c -> new CarteiraModel(c.getId(), c.getNome(), c.getDescricao(),
							c.getValorInvestido(), c.getRentabilidade(), this, this))
					.toList();
			model.add(lista);
		} else {
			model.add(List.of(
					new CarteiraModel(1L, "Carteira Rico", "Renda variavel e FII", "30.000,00", "21%", this, this),
					new CarteiraModel(2L, "Carteira Santander", "ETF e Renda fixa", "200.000,00", "11%", this, this)));
		}
		model.notifyObservers();
	}

	@OnChange
	public void onChage(MenuHost contextApp) {
		this.contextApp = contextApp;
		model.notifyObservers();
	}

	@Override
	public void update(Carteira carteira) {
		if (model != null) {
			model.notifyObservers();
		}
	}

	@Override
	public void editar(CarteiraModel model) {
		contextApp.showContent(new CadastroCarteiraController(this, model, service, services));
	}

	@Override
	public void visualizar(CarteiraModel model) {
	}
}
