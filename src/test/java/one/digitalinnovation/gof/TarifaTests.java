package one.digitalinnovation.gof;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import one.digitalinnovation.gof.service.tarifa.TarifaPix;
import one.digitalinnovation.gof.service.tarifa.TarifaTed;

class TarifaTests {

	@Test
	void pixNaoTemTarifa() {
		assertEquals(BigDecimal.ZERO, new TarifaPix().calcular(new BigDecimal("300.00")));
	}

	@ParameterizedTest
	@CsvSource({ "50.00, 2.00", "300.00, 3.00", "333.33, 3.33", "4000.00, 10.00" })
	void tedCobraUmPorCentoComMinimoEMaximo(BigDecimal valor, BigDecimal tarifa) {
		assertEquals(tarifa, new TarifaTed().calcular(valor));
	}

}
