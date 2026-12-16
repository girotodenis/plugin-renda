package com.dsg.nexusmod.renda.presentation.view.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.UIManager;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.Moeda;

public class DonutChartPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int MAX_FATIAS_LEGENDA = 6;
	private static final Color[] PALETA = {
			new Color(0x3B82F6), new Color(0x7C5CD6), new Color(0x2EAD6B), new Color(0xF59E0B),
			new Color(0xE05A5A), new Color(0x14B8A6), new Color(0x8B5CF6), new Color(0xEC4899)
	};

	private List<FatiaGrafico> dados = List.of();
	private String textoVazio = "Sem dados para exibir";

	public DonutChartPanel() {
		setOpaque(false);
		setPreferredSize(new Dimension(380, 240));
	}

	public void setDados(List<FatiaGrafico> dados) {
		this.dados = dados == null ? List.of() : List.copyOf(dados);
		repaint();
	}

	public void setTextoVazio(String textoVazio) {
		this.textoVazio = textoVazio == null ? "" : textoVazio;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		Color texto = UIManager.getColor("Label.foreground");
		if (texto == null) {
			texto = Color.DARK_GRAY;
		}
		Color textoMudo = UIManager.getColor("Label.disabledForeground");
		if (textoMudo == null) {
			textoMudo = new Color(120, 120, 120);
		}

		List<FatiaGrafico> fatias = agruparParaLegenda(dados);
		BigDecimal total = dados.stream().map(FatiaGrafico::valor).reduce(Moeda.ZERO, BigDecimal::add);
		if (fatias.isEmpty() || total.signum() <= 0) {
			g2.setColor(textoMudo);
			g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(textoVazio, Math.max(8, (getWidth() - fm.stringWidth(textoVazio)) / 2),
					getHeight() / 2);
			g2.dispose();
			return;
		}

		int largura = getWidth();
		int altura = getHeight();
		int padding = 14;
		int larguraLegenda = Math.min(210, Math.max(130, largura / 2));
		int diametro = Math.min(200, Math.max(76, Math.min(altura - 2 * padding - 8,
				largura - larguraLegenda - 3 * padding)));
		double centroX = padding + diametro / 2.0;
		double centroY = altura / 2.0;
		double larguraAnel = Math.max(12, diametro * 0.17);
		double diametroTraco = Math.max(10, diametro - larguraAnel);

		double angulo = -90;
		for (int i = 0; i < dados.size(); i++) {
			FatiaGrafico fatia = dados.get(i);
			double proporcao = fatia.valor().doubleValue() / total.doubleValue();
			double arco = proporcao * 360.0;
			if (arco <= 0) {
				continue;
			}
			g2.setColor(PALETA[i % PALETA.length]);
			g2.setStroke(new BasicStroke((float) larguraAnel, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
			Arc2D.Double forma = new Arc2D.Double(centroX - diametroTraco / 2, centroY - diametroTraco / 2,
					diametroTraco, diametroTraco, angulo, arco, Arc2D.OPEN);
			g2.draw(forma);
			angulo += arco;
		}

		g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
		FontMetrics fmTotal = g2.getFontMetrics();
		String rotuloTotal = "Total";
		g2.setColor(textoMudo);
		g2.drawString(rotuloTotal, (int) Math.round(centroX - fmTotal.stringWidth(rotuloTotal) / 2.0),
				(int) Math.round(centroY - 4));
		g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
		FontMetrics fmValor = g2.getFontMetrics();
		String valorTotal = Moeda.formatarCompacto(total);
		g2.setColor(texto);
		g2.drawString(valorTotal, (int) Math.round(centroX - fmValor.stringWidth(valorTotal) / 2.0),
				(int) Math.round(centroY + fmValor.getAscent() + 2));

		int xLegenda = padding * 2 + diametro + 6;
		int larguraTexto = Math.max(60, largura - xLegenda - padding);
		int y = Math.max(24, (altura - fatias.size() * 34) / 2 + 14);
		for (int i = 0; i < fatias.size(); i++) {
			FatiaGrafico fatia = fatias.get(i);
			g2.setColor(PALETA[i % PALETA.length]);
			g2.fillRoundRect(xLegenda, y - 9, 10, 10, 3, 3);
			g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
			FontMetrics fmLegenda = g2.getFontMetrics();
			String rotulo = cortar(fatia.rotulo(), fmLegenda, larguraTexto - 18);
			g2.setColor(texto);
			g2.drawString(rotulo, xLegenda + 16, y);
			g2.setFont(getFont().deriveFont(Font.PLAIN, 10f));
			BigDecimal percentual = fatia.valor().multiply(BigDecimal.valueOf(100))
					.divide(total, 0, RoundingMode.HALF_UP);
			String detalhe = Moeda.formatarCompacto(fatia.valor()) + "  •  " + percentual + "%";
			g2.setColor(textoMudo);
			g2.drawString(detalhe, xLegenda + 16, y + 13);
			y += 34;
		}
		g2.dispose();
	}

	private static List<FatiaGrafico> agruparParaLegenda(List<FatiaGrafico> dados) {
		List<FatiaGrafico> filtradas = dados.stream().filter(fatia -> fatia.valor().signum() > 0).toList();
		if (filtradas.size() <= MAX_FATIAS_LEGENDA) {
			return filtradas;
		}
		List<FatiaGrafico> visiveis = new ArrayList<>(filtradas.subList(0, MAX_FATIAS_LEGENDA - 1));
		BigDecimal outros = filtradas.subList(MAX_FATIAS_LEGENDA - 1, filtradas.size()).stream()
				.map(FatiaGrafico::valor).reduce(Moeda.ZERO, BigDecimal::add);
		visiveis.add(new FatiaGrafico("Outros", outros));
		return visiveis;
	}

	private static String cortar(String texto, FontMetrics fm, int larguraMaxima) {
		if (texto == null) {
			return "";
		}
		if (fm.stringWidth(texto) <= larguraMaxima) {
			return texto;
		}
		String reticencias = "…";
		String resultado = texto;
		while (!resultado.isEmpty() && fm.stringWidth(resultado + reticencias) > larguraMaxima) {
			resultado = resultado.substring(0, resultado.length() - 1);
		}
		return resultado + reticencias;
	}
}
