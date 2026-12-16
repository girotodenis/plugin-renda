package com.dsg.nexusmod.renda.controller;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.model.ModelObserver;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.renda.entidade.Carteira;
import com.dsg.nexusmod.renda.model.CarteiraCommand;
import com.dsg.nexusmod.renda.model.CarteiraModel;
import com.dsg.nexusmod.renda.model.CarteirasModel;
import com.dsg.nexusmod.renda.view.TelaCarteiraPanel;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class CarteiraController implements ControllerContent<TelaCarteiraPanel>,
		ModelObserver<Carteira>, CarteiraCommand {

	private TelaCarteiraPanel panel;
	private final PluginServices services;

	CarteirasModel model;
	MenuHost contextApp;

	public CarteiraController() {
		this(null);
	}

	public CarteiraController(PluginServices services) {
		this.services = services;
	}

	@Override
	public TelaCarteiraPanel getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(MenuHost contextApp) {
		this.contextApp = contextApp;

		model = new CarteirasModel(new ArrayList<CarteiraModel>());
		this.panel = new TelaCarteiraPanel(model);

		panel.btnCriarCarteira.addActionListener(e -> {
			contextApp.showContent(new CadastroCarteiraController(this,
					new CarteiraModel(null, "", "", "", "", this, this), services));
		});

		List<CarteiraModel> lista = List.of(
				new CarteiraModel(1l, "Carteira Rico", "Renda variavel e FII", "30.000,00", "21%", this, this),
				new CarteiraModel(2l, "Carteira Santander", "ETF e Renda fixa", "200.000,00", "11%", this, this));
		model.add(lista);

		model.notifyObservers();
	}

	@OnChange
	public void onChage(MenuHost contextApp) {
		this.contextApp = contextApp;
		model.notifyObservers();
	}

	@Override
	public void update(Carteira carteira) {
		model.notifyObservers();
	}

	@Override
	public void editar(CarteiraModel model) {
		contextApp.showContent(new CadastroCarteiraController(this, model, services));
	}

	@Override
	public void visualizar(CarteiraModel model) {
	}
}
