package com.dsg.nexusmod.renda.presentation.model;

import java.util.Map;

import com.dsg.nexusmod.model.ModelObserver;
import com.dsg.nexusmod.model.ObservableModel;
import com.dsg.nexusmod.renda.domain.Carteira;
import com.dsg.nexusmod.renda.domain.CarteiraValidator;
import com.dsg.nexusmod.renda.domain.Validator;

public class CarteiraModel {

	private final ObservableModel<Carteira> observable;
	private CarteiraCommand command = null;
	 private Validator<Carteira> validator;
	 
	public CarteiraModel(Carteira carteira) {
		this.observable = new ObservableModel<>(carteira);
		this.validator = new CarteiraValidator();
	}
	
	public CarteiraModel(Long id, String nome, String descricao, String valorInvestido, String rentabilidade, 
			ModelObserver<Carteira> obsevador,CarteiraCommand command) {
		this.observable = new ObservableModel<>(new Carteira(id, nome, descricao, valorInvestido, rentabilidade));
		addObserver(obsevador);
		this.command = command;
		this.validator = new CarteiraValidator();
	}
	
	public Carteira getModel() {
		return observable.getModel();
	}

	public void addObserver(ModelObserver<Carteira> observer) {
		observable.addObserver(observer);
	}

	public void removeObserver(ModelObserver<Carteira> observer) {
		observable.removeObserver(observer);
	}

	public void clearObservers() {
		observable.clearObservers();
	}

	public void notifyObservers() {
		observable.notifyObservers();
	}

	public void setCommand(CarteiraCommand command) {
		this.command = command;
	}

	public String getNome() {
		return getModel().getNome();
	}

	public String getDescricao() {
		return getModel().getDescricao();
	}
	public void setNome(String nome) {
		getModel().setNome(nome);
	}
	
	public void setDescricao(String descricao) {
		getModel().setDescricao(descricao);
	}

	public String getValorInvestido() {
		return getModel().getValorInvestido();
	}

	public String getRentabilidade() {
		return getModel().getRentabilidade();
	}
	
	public Map<String, String> validate() {
        return validator.validate(getModel());
    }


	public void execute(CarteiraCommand.COMMAND event) {
		
		if(command == null || event == null) {
			System.out.println(" - "+command+" - "+event);
			return;
		}
		
		if(CarteiraCommand.COMMAND.EDIT == event) {
			command.editar(this);
		}else if(CarteiraCommand.COMMAND.VIEW == event) {
			command.visualizar(this);
		}
	}

	

}
