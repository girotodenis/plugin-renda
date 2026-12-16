package com.dsg.nexusmod.renda.presentation.controller;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.MenuHost;
import com.dsg.nexusmod.controller.NotificationService;
import com.dsg.nexusmod.renda.application.RendaServices;
import com.dsg.nexusmod.ui.TaskNotificationType;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public abstract class RendaControllerSupport<T extends JPanel> implements ControllerContent<T> {

	protected final T panel;
	protected final RendaServices services;
	protected MenuHost root;
	protected NotificationService notifications;

	protected RendaControllerSupport(T panel, RendaServices services) {
		this.panel = panel;
		this.services = services;
	}

	@Override
	public T getPanel() {
		return panel;
	}

	@OnInit
	public void onInit(MenuHost contextApp) {
		ligar(contextApp);
		carregar();
	}

	@OnChange
	public void onChange(MenuHost contextApp) {
		ligar(contextApp);
		carregar();
	}

	private void ligar(MenuHost contextApp) {
		this.root = contextApp;
		if (contextApp instanceof NotificationService service) {
			this.notifications = service;
		}
	}

	protected abstract void carregar();

	protected void notificar(String mensagem, TaskNotificationType tipo) {
		if (notifications != null) {
			notifications.addNotification(mensagem, tipo);
		}
	}

	protected void avisar(String mensagem) {
		JOptionPane.showMessageDialog(panel, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
	}

	protected boolean confirmar(String mensagem) {
		return JOptionPane.showConfirmDialog(panel, mensagem, "Confirmar", JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
	}

	protected void tratarErro(RuntimeException excecao) {
		String mensagem = excecao.getMessage() == null || excecao.getMessage().isBlank()
				? "Ocorreu um erro ao acessar os dados"
				: excecao.getMessage();
		notificar(mensagem, TaskNotificationType.ERROR);
		avisar(mensagem);
	}
}
