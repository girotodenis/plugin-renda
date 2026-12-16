package com.dsg.nexusmod.renda.controller;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.renda.RendaActivator;
import com.dsg.nexusmod.controller.ControllerRoot;
import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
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
	
	@Override
	public CadastroCarteiraPanel getPanel() {
		return panel;
	}

	
	public CadastroCarteiraController(CarteiraController pai, CarteiraModel model) {
		this.model = model;
		this.pai = pai;
	}

	@OnInit
	public void onInit(ControllerRoot contextApp) {	
	}

	@OnChange
	public void onChage(ControllerRoot contextApp) {
		
		if (this.panel != null) {
			this.model.removeObserver(this.panel);
		}
		this.panel = new CadastroCarteiraPanel(model);
		
		this.panel.botaoSalvar.addActionListener(e ->{
			
			this.panel.salvarCarteira((model)->{
				contextApp.addNotification("Salvou com sucesso", TaskNotificationType.INFO);
				
				boolean isCreate = model.getModel().getId()==null;
				
				//salva banco
				
				if(isCreate) {
					model.getModel().setRentabilidade("0%");
					model.getModel().setValorInvestido("0");
					model.getModel().setId(Long.valueOf(this.model.getNome().hashCode()));
					pai.model.add(this.model);
				}

				var carteira = model.getModel();
				RendaActivator.publicarEvento(new CarteiraAlteradaEvent(carteira.getId(), carteira.getNome()));

				contextApp.showContent(pai);
			});
		} 
		);
		
		this.panel.botaoLimpar.addActionListener(e -> {
			panel.limparCampos();
			contextApp.showContent(pai);
		});
		
		this.model.notifyObservers();
	}

	@OnHide
	public void onHide() {
		if (this.panel != null) {
			this.model.removeObserver(this.panel);
		}
	}

}
