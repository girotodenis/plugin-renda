package com.dsg.nexusmod.renda;

import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.ui.AppUtilities;

public class Teste {

	public static void main(String[] args) {
		var app = AppUtilities.builder()
				.size(1224, 768).title("Teste NexusMod").build()
				.getMain();
		app.addMenuItem(ScreenDefinition.builder()
				.id("renda.carteira")
				.title("Carteira")
				.group("Meu Dinenhiro")
				.order(1)
				.iconDescription("FileChooser.detailsViewIcon")
				.factory(() -> new com.dsg.nexusmod.renda.presentation.controller.CarteiraController())
				.build());
		app.getPanel().loadMenu();
	}
}
