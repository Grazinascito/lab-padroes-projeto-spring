package one.digitalinnovation.gof.service.impl;

import java.math.BigDecimal;

final class Dinheiro {

	private static final BigDecimal MAXIMO = new BigDecimal("99999999999999999.99");

	private Dinheiro() {
	}

	// A coluna do banco guarda até 17 dígitos inteiros e 2 casas decimais.
	static boolean cabeNoBanco(BigDecimal valor) {
		return valor.compareTo(MAXIMO) <= 0 && valor.stripTrailingZeros().scale() <= 2;
	}

}
