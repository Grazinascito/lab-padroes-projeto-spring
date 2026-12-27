package one.digitalinnovation.gof.service.validacao;

import java.math.BigDecimal;

import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Transferencia;

public class ValidadorLimite extends ValidadorTransferencia {

	private static final BigDecimal LIMITE = new BigDecimal("5000.00");

	@Override
	protected void verificar(Transferencia transferencia) {
		if (transferencia.getValor().compareTo(LIMITE) > 0) {
			throw new RegraNegocioException("O limite por transferência é de R$ 5.000,00");
		}
	}

}
