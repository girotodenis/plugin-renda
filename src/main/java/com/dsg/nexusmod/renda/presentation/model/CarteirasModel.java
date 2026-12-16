package com.dsg.nexusmod.renda.presentation.model;

import java.util.List;

import com.dsg.nexusmod.model.ModelObserver;
import com.dsg.nexusmod.model.ObservableModel;

public class CarteirasModel {

    private final ObservableModel<List<CarteiraModel>> observable;

    public CarteirasModel(List<CarteiraModel> carteiras) {
        this.observable = new ObservableModel<>(carteiras);
    }

    public List<CarteiraModel> getModel() {
        return observable.getModel();
    }

    public void addObserver(ModelObserver<List<CarteiraModel>> observer) {
        observable.addObserver(observer);
    }

    public void removeObserver(ModelObserver<List<CarteiraModel>> observer) {
        observable.removeObserver(observer);
    }

    public void clearObservers() {
        observable.clearObservers();
    }

    public void notifyObservers() {
        observable.notifyObservers();
    }

	public void add(List<CarteiraModel> lista) {
		
		if(lista==null || lista.isEmpty()) {
			
			getModel().clear();
		}else {
			getModel().addAll(lista);
			getModel().sort((o1,o2)-> o1.getNome().compareTo(o2.getNome()));
		}
		notifyObservers();
	}
	
	public void add(CarteiraModel modal) {
		
		if(modal==null ) 
			return;
		
		getModel().add(modal);
		getModel().sort((o1,o2)-> o1.getNome().compareTo(o2.getNome()));
		notifyObservers();
	}

}
