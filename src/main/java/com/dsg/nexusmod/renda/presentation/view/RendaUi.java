package com.dsg.nexusmod.renda.presentation.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

import com.dsg.nexusmod.renda.domain.Moeda;

public final class RendaUi {

	public static final Color VERDE = new Color(0x2EAD6B);
	public static final Color VERMELHO = new Color(0xE05A5A);
	public static final Color AZUL = new Color(0x3B82F6);
	public static final Color ROXO = new Color(0x7C5CD6);
	public static final Color LARANJA = new Color(0xF59E0B);
	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private RendaUi() {
	}

	public static JPanel pagina() {
		JPanel pagina = new JPanel(new BorderLayout(0, 16));
		pagina.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		return pagina;
	}

	public static JPanel cabecalho(String titulo, String subtitulo, JComponent... acoes) {
		JPanel cabecalho = new JPanel(new BorderLayout(16, 0));
		cabecalho.setOpaque(false);
		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
		JLabel tituloLabel = new JLabel(titulo);
		tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.BOLD, 22f));
		tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		textos.add(tituloLabel);
		if (subtitulo != null && !subtitulo.isBlank()) {
			JLabel subLabel = new JLabel(subtitulo);
			subLabel.setFont(subLabel.getFont().deriveFont(Font.PLAIN, 12f));
			subLabel.setForeground(textoMudo());
			subLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
			subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(subLabel);
		}
		cabecalho.add(textos, BorderLayout.CENTER);
		if (acoes != null && acoes.length > 0) {
			JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
			painelAcoes.setOpaque(false);
			for (JComponent acao : acoes) {
				painelAcoes.add(acao);
			}
			cabecalho.add(painelAcoes, BorderLayout.EAST);
		}
		return cabecalho;
	}

	public static JPanel painelVertical() {
		return new VerticalPanel();
	}

	public static javax.swing.JScrollPane scrollVertical(JComponent conteudo) {
		javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(conteudo);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		return scroll;
	}

	public static JPanel cartao(LayoutManager layout) {
		CardPanel cartao = new CardPanel(layout);
		cartao.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		return cartao;
	}

	public static JPanel cartaoResumo(String titulo, String valor, Color cor, String detalhe) {
		JPanel cartao = cartao(null);
		cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
		JLabel tituloLabel = new JLabel(titulo);
		tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.PLAIN, 12f));
		tituloLabel.setForeground(textoMudo());
		tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel valorLabel = new JLabel(valor);
		valorLabel.setFont(valorLabel.getFont().deriveFont(Font.BOLD, 24f));
		valorLabel.setForeground(cor);
		valorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		valorLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
		cartao.add(tituloLabel);
		cartao.add(valorLabel);
		if (detalhe != null && !detalhe.isBlank()) {
			JLabel detalheLabel = new JLabel(detalhe);
			detalheLabel.setFont(detalheLabel.getFont().deriveFont(Font.PLAIN, 11f));
			detalheLabel.setForeground(textoMudo());
			detalheLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			cartao.add(detalheLabel);
		}
		cartao.setPreferredSize(new Dimension(180, 108));
		return cartao;
	}

	public static JPanel cartaoResumoMes(BigDecimal entradas, BigDecimal saidas) {
		JPanel cartao = cartao(null);
		cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
		JLabel tituloLabel = new JLabel("Resumo do mês");
		tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.PLAIN, 12f));
		tituloLabel.setForeground(textoMudo());
		tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		cartao.add(tituloLabel);
		cartao.add(Box.createVerticalStrut(6));
		JLabel entradasLabel = new JLabel("Entradas  " + Moeda.formatar(entradas));
		entradasLabel.setFont(entradasLabel.getFont().deriveFont(Font.BOLD, 13f));
		entradasLabel.setForeground(VERDE);
		entradasLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel saidasLabel = new JLabel("Saídas     " + Moeda.formatar(saidas));
		saidasLabel.setFont(saidasLabel.getFont().deriveFont(Font.BOLD, 13f));
		saidasLabel.setForeground(VERMELHO);
		saidasLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		saidasLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
		cartao.add(entradasLabel);
		cartao.add(saidasLabel);
		cartao.setPreferredSize(new Dimension(180, 108));
		return cartao;
	}

	public static JLabel secao(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	public static JLabel textoMudo(String texto) {
		JLabel label = new JLabel(texto);
		label.setForeground(textoMudo());
		label.setFont(label.getFont().deriveFont(Font.PLAIN, 12f));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	public static JButton botaoPrimario(String texto) {
		JButton botao = new JButton(texto);
		botao.setFont(botao.getFont().deriveFont(Font.BOLD));
		botao.setMargin(new java.awt.Insets(6, 14, 6, 14));
		botao.putClientProperty("JButton.buttonType", "roundRect");
		return botao;
	}

	public static JButton botaoSecundario(String texto) {
		JButton botao = new JButton(texto);
		botao.setFont(botao.getFont().deriveFont(Font.PLAIN));
		botao.setMargin(new java.awt.Insets(4, 10, 4, 10));
		botao.putClientProperty("JButton.buttonType", "roundRect");
		return botao;
	}

	public static String data(LocalDate data) {
		return data == null ? "" : DATA.format(data);
	}

	public static Color textoMudo() {
		Color cor = UIManager.getColor("Label.disabledForeground");
		return cor != null ? cor : new Color(120, 120, 120);
	}

	public static Color corPorValor(BigDecimal valor) {
		if (valor == null) {
			return textoMudo();
		}
		if (valor.signum() < 0) {
			return VERMELHO;
		}
		if (valor.signum() > 0) {
			return VERDE;
		}
		return textoMudo();
	}

	public static Color corBorda() {
		Color cor = UIManager.getColor("Component.borderColor");
		if (cor != null) {
			return cor;
		}
		Color fundo = UIManager.getColor("Panel.background");
		return fundo != null ? fundo.darker() : new Color(200, 200, 200);
	}

	private static Color misturar(Color a, Color b, double pesoB) {
		double pesoA = 1 - pesoB;
		return new Color(
				(int) Math.round(a.getRed() * pesoA + b.getRed() * pesoB),
				(int) Math.round(a.getGreen() * pesoA + b.getGreen() * pesoB),
				(int) Math.round(a.getBlue() * pesoA + b.getBlue() * pesoB));
	}

	public static Locale locale() {
		return Locale.forLanguageTag("pt-BR");
	}

	private static final class VerticalPanel extends JPanel implements javax.swing.Scrollable {

		private static final long serialVersionUID = 1L;

		private VerticalPanel() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
			return Math.max(16, visibleRect.height - 32);
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}

	private static final class CardPanel extends JPanel {

		private static final long serialVersionUID = 1L;

		private CardPanel(LayoutManager layout) {
			super(layout);
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			Color base = UIManager.getColor("Panel.background");
			if (base == null) {
				base = Color.WHITE;
			}
			double luminancia = (0.2126 * base.getRed() + 0.7152 * base.getGreen() + 0.0722 * base.getBlue()) / 255.0;
			Color fundo = luminancia < 0.5 ? misturar(base, Color.WHITE, 0.12)
					: misturar(base, Color.WHITE, 0.72);
			Color borda = corBorda();
			RoundRectangle2D forma = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0,
					14, 14);
			g2.setColor(fundo);
			g2.fill(forma);
			g2.setColor(borda);
			g2.setStroke(new BasicStroke(1f));
			g2.draw(forma);
			g2.dispose();
			super.paintComponent(g);
		}
	}
}
