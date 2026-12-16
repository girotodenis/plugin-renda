package com.dsg.nexusmod.renda.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class Moeda {

	public static final BigDecimal ZERO = new BigDecimal("0.00");
	private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

	private Moeda() {
	}

	public static BigDecimal normalizar(BigDecimal valor) {
		return (valor == null ? ZERO : valor).setScale(2, RoundingMode.HALF_UP);
	}

	public static long centavos(BigDecimal valor) {
		return normalizar(valor).movePointRight(2).longValueExact();
	}

	public static BigDecimal deCentavos(Long centavos) {
		return BigDecimal.valueOf(centavos == null ? 0L : centavos, 2);
	}

	public static BigDecimal parse(String texto) {
		if (texto == null) {
			throw new IllegalArgumentException("Informe um valor monetário");
		}
		String textoLimpo = texto.trim().replace("R$", "").replace("\u00A0", "").replace(" ", "");
		if (textoLimpo.isEmpty()) {
			throw new IllegalArgumentException("Informe um valor monetário");
		}
		boolean negativo = textoLimpo.startsWith("-");
		if (negativo || textoLimpo.startsWith("+")) {
			textoLimpo = textoLimpo.substring(1);
		}
		int ultimaVirgula = textoLimpo.lastIndexOf(',');
		int ultimoPonto = textoLimpo.lastIndexOf('.');
		if (ultimaVirgula >= 0 && ultimoPonto >= 0) {
			if (ultimaVirgula > ultimoPonto) {
				textoLimpo = textoLimpo.replace(".", "").replace(',', '.');
			} else {
				textoLimpo = textoLimpo.replace(",", "");
			}
		} else if (ultimaVirgula >= 0) {
			textoLimpo = textoLimpo.replace(".", "").replace(',', '.');
		} else if (ultimoPonto >= 0 && textoLimpo.matches("\\d{1,3}(\\.\\d{3})+")) {
			textoLimpo = textoLimpo.replace(".", "");
		}
		if (!textoLimpo.matches("\\d+(\\.\\d+)?")) {
			throw new IllegalArgumentException("Valor inválido: " + texto);
		}
		BigDecimal valor = new BigDecimal(textoLimpo).setScale(2, RoundingMode.HALF_UP);
		return negativo ? valor.negate() : valor;
	}

	public static String formatar(BigDecimal valor) {
		NumberFormat formato = NumberFormat.getCurrencyInstance(PT_BR);
		formato.setMinimumFractionDigits(2);
		formato.setMaximumFractionDigits(2);
		return formato.format(normalizar(valor));
	}

	public static String formatarCompacto(BigDecimal valor) {
		BigDecimal normalizado = normalizar(valor);
		BigDecimal absoluto = normalizado.abs();
		if (absoluto.compareTo(BigDecimal.valueOf(1_000_000)) >= 0) {
			return "R$ " + normalizado.divide(BigDecimal.valueOf(1_000_000), 1, RoundingMode.HALF_UP)
					.toPlainString().replace('.', ',') + " mi";
		}
		if (absoluto.compareTo(BigDecimal.valueOf(1_000)) >= 0) {
			return "R$ " + normalizado.divide(BigDecimal.valueOf(1_000), 1, RoundingMode.HALF_UP)
					.toPlainString().replace('.', ',') + " mil";
		}
		return formatar(normalizado);
	}
}
