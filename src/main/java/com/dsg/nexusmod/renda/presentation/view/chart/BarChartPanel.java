package com.dsg.nexusmod.renda.presentation.view.chart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.UIManager;

import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.ResumoMensal;

public class BarChartPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Color COR_ENTRADA = new Color(0x2EAD6B);
	private static final Color COR_SAIDA = new Color(0xE05A5A);
	private static final DateTimeFormatter MES_CURTO = DateTimeFormatter.ofPattern("MM/yy");
	private static final DateTimeFormatter MES_COMPACTO = DateTimeFormatter.ofPattern("MM");

	private List<ResumoMensal> dados = List.of();

	public BarChartPanel() {
		setOpaque(false);
		setPreferredSize(new Dimension(380, 240));
	}

	public void setDados(List<ResumoMensal> dados) {
		this.dados = dados == null ? List.of() : List.copyOf(dados);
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
		Color grade = new Color(texto.getRed(), texto.getGreen(), texto.getBlue(), 32);

		int largura = getWidth();
		int altura = getHeight();
		int margemEsquerda = 78;
		int margemDireita = 16;
		int margemTopo = 34;
		int margemBase = 34;
		int larguraPlot = Math.max(10, largura - margemEsquerda - margemDireita);
		int alturaPlot = Math.max(10, altura - margemTopo - margemBase);
		int baseY = margemTopo + alturaPlot;

		desenharLegenda(g2, texto, margemEsquerda);

		double maximoBruto = 0;
		boolean temMovimentacao = false;
		for (ResumoMensal mes : dados) {
			maximoBruto = Math.max(maximoBruto, mes.entradas().doubleValue());
			maximoBruto = Math.max(maximoBruto, mes.saidas().doubleValue());
			if (mes.entradas().signum() > 0 || mes.saidas().signum() > 0) {
				temMovimentacao = true;
			}
		}
		double maximo = niceMax(maximoBruto);

		g2.setFont(getFont().deriveFont(11f));
		FontMetrics fmLinha = g2.getFontMetrics();
		for (int i = 0; i <= 4; i++) {
			int y = baseY - (int) Math.round(alturaPlot * (i / 4.0));
			g2.setColor(grade);
			g2.setStroke(new BasicStroke(1f));
			g2.drawLine(margemEsquerda, y, margemEsquerda + larguraPlot, y);
			String rotulo = Moeda.formatarCompacto(BigDecimal.valueOf(maximo * i / 4.0));
			g2.setColor(textoMudo);
			g2.drawString(rotulo, margemEsquerda - fmLinha.stringWidth(rotulo) - 8, y + 4);
		}

		if (!temMovimentacao || dados.isEmpty()) {
			g2.setColor(textoMudo);
			g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
			centralizar(g2, "Sem movimentações no período", margemEsquerda + larguraPlot / 2,
					margemTopo + alturaPlot / 2, larguraPlot);
			g2.dispose();
			return;
		}

		double larguraGrupo = (double) larguraPlot / dados.size();
		int larguraBarra = (int) Math.max(6, Math.min(18, larguraGrupo * 0.22));
		int espacoBarra = 4;
		int larguraPar = larguraBarra * 2 + espacoBarra;
		Font fonteMes = getFont().deriveFont(11f);

		for (int i = 0; i < dados.size(); i++) {
			ResumoMensal mes = dados.get(i);
			int inicioGrupo = margemEsquerda + (int) Math.round(i * larguraGrupo);
			int xPar = inicioGrupo + Math.max(0, (int) Math.round((larguraGrupo - larguraPar) / 2.0));
			int alturaEntrada = alturaBarra(mes.entradas(), maximo, alturaPlot);
			int alturaSaida = alturaBarra(mes.saidas(), maximo, alturaPlot);

			g2.setColor(COR_ENTRADA);
			desenharBarra(g2, xPar, baseY - alturaEntrada, larguraBarra, alturaEntrada);
			g2.setColor(COR_SAIDA);
			desenharBarra(g2, xPar + larguraBarra + espacoBarra, baseY - alturaSaida, larguraBarra, alturaSaida);

			String rotuloMes = larguraGrupo >= 42 ? MES_CURTO.format(mes.mes()) : MES_COMPACTO.format(mes.mes());
			g2.setColor(textoMudo);
			g2.setFont(fonteMes);
			FontMetrics fmMes = g2.getFontMetrics();
			int xTexto = inicioGrupo + (int) Math.round((larguraGrupo - fmMes.stringWidth(rotuloMes)) / 2.0);
			g2.drawString(rotuloMes, Math.max(inicioGrupo, xTexto), baseY + 18);
		}

		g2.setColor(grade);
		g2.drawLine(margemEsquerda, baseY, margemEsquerda + larguraPlot, baseY);
		g2.dispose();
	}

	private void desenharLegenda(Graphics2D g2, Color texto, int x) {
		g2.setFont(getFont().deriveFont(11f));
		int y = 16;
		g2.setColor(COR_ENTRADA);
		g2.fillRoundRect(x, y - 8, 10, 10, 3, 3);
		g2.setColor(texto);
		g2.drawString("Entradas", x + 15, y + 1);
		int deslocamento = g2.getFontMetrics().stringWidth("Entradas") + 32;
		g2.setColor(COR_SAIDA);
		g2.fillRoundRect(x + deslocamento, y - 8, 10, 10, 3, 3);
		g2.setColor(texto);
		g2.drawString("Saídas", x + deslocamento + 15, y + 1);
	}

	private int alturaBarra(BigDecimal valor, double maximo, int alturaPlot) {
		if (valor == null || valor.signum() <= 0 || maximo <= 0) {
			return 0;
		}
		int altura = (int) Math.round(valor.doubleValue() / maximo * alturaPlot);
		return Math.max(2, altura);
	}

	private void desenharBarra(Graphics2D g2, int x, int y, int largura, int altura) {
		if (altura <= 0) {
			return;
		}
		g2.fillRoundRect(x, y, largura, altura, Math.min(6, altura), Math.min(6, altura));
	}

	private void centralizar(Graphics2D g2, String texto, int centroX, int centroY, int larguraMaxima) {
		FontMetrics fm = g2.getFontMetrics();
		String visivel = cortar(texto, fm, larguraMaxima - 16);
		g2.drawString(visivel, centroX - fm.stringWidth(visivel) / 2, centroY + fm.getAscent() / 2);
	}

	private static String cortar(String texto, FontMetrics fm, int larguraMaxima) {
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

	private static double niceMax(double valor) {
		if (valor <= 0) {
			return 1;
		}
		double magnitude = Math.pow(10, Math.floor(Math.log10(valor)));
		double normalizado = valor / magnitude;
		double fator;
		if (normalizado <= 1) {
			fator = 1;
		} else if (normalizado <= 2) {
			fator = 2;
		} else if (normalizado <= 2.5) {
			fator = 2.5;
		} else if (normalizado <= 5) {
			fator = 5;
		} else {
			fator = 10;
		}
		return fator * magnitude;
	}
}
