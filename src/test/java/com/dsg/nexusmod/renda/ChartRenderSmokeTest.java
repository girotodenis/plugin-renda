package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.renda.domain.FatiaGrafico;
import com.dsg.nexusmod.renda.domain.ResumoMensal;
import com.dsg.nexusmod.renda.presentation.view.chart.BarChartPanel;
import com.dsg.nexusmod.renda.presentation.view.chart.DonutChartPanel;

class ChartRenderSmokeTest {

	@Test
	void graficosRenderizamDadosEVazioSemErros() {
		assertDoesNotThrow(() -> {
			BarChartPanel barra = new BarChartPanel();
			barra.setSize(480, 280);
			barra.setDados(List.of(
					new ResumoMensal(YearMonth.of(2026, 5), new BigDecimal("100.00"), new BigDecimal("50.00")),
					new ResumoMensal(YearMonth.of(2026, 6), new BigDecimal("2000.00"), new BigDecimal("750.50"))));
			pintar(barra);
			barra.setDados(List.of());
			pintar(barra);

			DonutChartPanel donut = new DonutChartPanel();
			donut.setSize(480, 280);
			donut.setDados(List.of(new FatiaGrafico("Nubank", new BigDecimal("3000.00")),
					new FatiaGrafico("XP", new BigDecimal("5000.00"))));
			pintar(donut);
			donut.setDados(List.of());
			pintar(donut);
		});
	}

	private static void pintar(javax.swing.JComponent componente) {
		BufferedImage imagem = new BufferedImage(Math.max(1, componente.getWidth()),
				Math.max(1, componente.getHeight()), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			componente.paint(g);
		} finally {
			g.dispose();
		}
	}
}
