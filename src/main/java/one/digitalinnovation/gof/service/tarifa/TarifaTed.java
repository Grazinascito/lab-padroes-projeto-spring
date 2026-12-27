package one.digitalinnovation.gof.service.tarifa;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.TipoTransferencia;

/**
 * Cobra 1% do valor, com mínimo de R$ 2,00 e máximo de R$ 10,00. Os números são
 * fictícios.
 */
@Component
public class TarifaTed implements TarifaStrategy {

	private static final BigDecimal PERCENTUAL = new BigDecimal("0.01");
	private static final BigDecimal MINIMO = new BigDecimal("2.00");
	private static final BigDecimal MAXIMO = new BigDecimal("10.00");

	@Override
	public TipoTransferencia getTipo() {
		return TipoTransferencia.TED;
	}

	@Override
	public BigDecimal calcular(BigDecimal valor) {
		return valor.multiply(PERCENTUAL).setScale(2, RoundingMode.HALF_UP).max(MINIMO).min(MAXIMO);
	}

}
