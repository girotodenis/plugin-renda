package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.renda.domain.Moeda;

class MoedaTest {

	@Test
	void normalizaEConverteCentavosComPrecisaoDecimal() {
		assertEquals(new BigDecimal("10.30"), Moeda.normalizar(new BigDecimal("10.3")));
		assertEquals(1030L, Moeda.centavos(new BigDecimal("10.30")));
		assertEquals(new BigDecimal("10.30"), Moeda.deCentavos(1030L));
		assertEquals(new BigDecimal("0.30"),
				Moeda.deCentavos(Moeda.centavos(new BigDecimal("0.10")) + Moeda.centavos(new BigDecimal("0.20"))));
	}

	@Test
	void interpretaFormatosBrasileirosEInternacionais() {
		assertEquals(new BigDecimal("1234.56"), Moeda.parse("1.234,56"));
		assertEquals(new BigDecimal("1234.56"), Moeda.parse("R$ 1.234,56"));
		assertEquals(new BigDecimal("1234.56"), Moeda.parse("1,234.56"));
		assertEquals(new BigDecimal("1234.00"), Moeda.parse("1.234"));
		assertEquals(new BigDecimal("1234.56"), Moeda.parse("1234.56"));
		assertEquals(new BigDecimal("-50.25"), Moeda.parse("-50,25"));
	}

	@Test
	void rejeitaTextoNaoNumerico() {
		assertThrows(IllegalArgumentException.class, () -> Moeda.parse(""));
		assertThrows(IllegalArgumentException.class, () -> Moeda.parse("abc"));
		assertThrows(IllegalArgumentException.class, () -> Moeda.parse(null));
	}
}
