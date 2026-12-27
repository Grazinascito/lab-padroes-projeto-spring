package one.digitalinnovation.gof.service.validacao;

import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Transferencia;

public class ValidadorSaldo extends ValidadorTransferencia {

	@Override
	protected void verificar(Transferencia transferencia) {
		// A tarifa também sai da conta de origem.
		if (transferencia.getOrigem().getSaldo().compareTo(transferencia.getTotal()) < 0) {
			throw new RegraNegocioException("Saldo insuficiente");
		}
	}

}
