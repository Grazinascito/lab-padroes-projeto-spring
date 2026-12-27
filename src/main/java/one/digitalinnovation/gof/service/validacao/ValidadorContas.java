package one.digitalinnovation.gof.service.validacao;

import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Transferencia;

public class ValidadorContas extends ValidadorTransferencia {

	@Override
	protected void verificar(Transferencia transferencia) {
		if (transferencia.getOrigem().getId().equals(transferencia.getDestino().getId())) {
			throw new RegraNegocioException("A conta de destino deve ser diferente da conta de origem");
		}
	}

}
