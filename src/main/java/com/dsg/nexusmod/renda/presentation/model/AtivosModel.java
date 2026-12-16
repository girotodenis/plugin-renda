package com.dsg.nexusmod.renda.presentation.model;

import java.util.List;

import com.dsg.nexusmod.model.ModelObserver;
import com.dsg.nexusmod.model.ObservableModel;
import com.dsg.nexusmod.renda.domain.Ativo;
import com.dsg.nexusmod.renda.domain.Carteira;

public class AtivosModel {

	private final ObservableModel<List<Ativo>> observable;
	private Carteira carteira;

    public AtivosModel(List<Ativo> ativos) {
        this.observable = new ObservableModel<>(ativos);
    }

    public List<Ativo> getModel() {
        return observable.getModel();
    }

    public void addObserver(ModelObserver<List<Ativo>> observer) {
        observable.addObserver(observer);
    }

    public void removeObserver(ModelObserver<List<Ativo>> observer) {
        observable.removeObserver(observer);
    }

    public void clearObservers() {
        observable.clearObservers();
    }

    public void notifyObservers() {
        observable.notifyObservers();
    }
    
    

    public Carteira getCarteira() {
		return carteira;
	}



	public void setCarteira(Carteira carteira) {
		this.carteira = carteira;
	}



	public void adicionar(Ativo ativo) {
        getModel().add(ativo);
        notifyObservers();
    }

    public void remover(Ativo ativo) {
        getModel().remove(ativo);
        notifyObservers();
    }

    public void atualizar() {
        notifyObservers();
    }
}