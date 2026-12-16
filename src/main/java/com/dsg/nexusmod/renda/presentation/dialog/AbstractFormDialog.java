package com.dsg.nexusmod.renda.presentation.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.renda.presentation.view.RendaUi;

public abstract class AbstractFormDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	private final JLabel erro = new JLabel(" ");
	private final JPanel formulario = new JPanel(new GridBagLayout());
	private final Component pai;
	private boolean confirmado;
	private boolean montado;

	protected AbstractFormDialog(Component pai, String titulo) {
		super(windowAncestor(pai), titulo, Dialog.ModalityType.APPLICATION_MODAL);
		this.pai = pai;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		formulario.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
		erro.setForeground(RendaUi.VERMELHO);
		erro.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));

		add(formulario, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(8, 8));
		rodape.setBorder(BorderFactory.createEmptyBorder(4, 0, 12, 12));
		rodape.add(erro, BorderLayout.CENTER);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		JButton cancelar = RendaUi.botaoSecundario("Cancelar");
		cancelar.addActionListener(evento -> dispose());
		JButton salvar = RendaUi.botaoPrimario("Salvar");
		salvar.addActionListener(evento -> tentarSalvar());
		botoes.add(cancelar);
		botoes.add(salvar);
		rodape.add(botoes, BorderLayout.EAST);
		add(rodape, BorderLayout.SOUTH);
		getRootPane().setDefaultButton(salvar);
	}

	private static Window windowAncestor(Component componente) {
		if (componente == null) {
			return null;
		}
		Window janela = SwingUtilities.getWindowAncestor(componente);
		if (janela != null) {
			return janela;
		}
		return componente instanceof Window window ? window : null;
	}

	protected abstract void construirFormulario(JPanel formulario);

	protected abstract void salvar();

	public boolean abrir() {
		if (!montado) {
			construirFormulario(formulario);
			montado = true;
			pack();
			setMinimumSize(new Dimension(Math.max(420, getWidth()), getHeight()));
		}
		setLocationRelativeTo(pai == null ? getOwner() : pai);
		setVisible(true);
		return confirmado;
	}

	private void tentarSalvar() {
		try {
			salvar();
			confirmado = true;
			dispose();
		} catch (RuntimeException excecao) {
			String mensagem = excecao.getMessage() == null || excecao.getMessage().isBlank()
					? "Não foi possível salvar"
					: excecao.getMessage();
			erro.setText("<html><div style='width:300px'>" + escaparHtml(mensagem) + "</div></html>");
			erro.setToolTipText(mensagem);
			pack();
		}
	}

	private static String escaparHtml(String texto) {
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	protected static void adicionarCampo(JPanel formulario, int linha, String rotulo, JComponent campo) {
		GridBagConstraints rotuloGbc = new GridBagConstraints();
		rotuloGbc.gridx = 0;
		rotuloGbc.gridy = linha;
		rotuloGbc.anchor = GridBagConstraints.WEST;
		rotuloGbc.insets = new Insets(6, 4, 6, 12);
		formulario.add(new JLabel(rotulo), rotuloGbc);

		GridBagConstraints campoGbc = new GridBagConstraints();
		campoGbc.gridx = 1;
		campoGbc.gridy = linha;
		campoGbc.weightx = 1;
		campoGbc.fill = GridBagConstraints.HORIZONTAL;
		campoGbc.insets = new Insets(6, 0, 6, 4);
		formulario.add(campo, campoGbc);
	}
}
