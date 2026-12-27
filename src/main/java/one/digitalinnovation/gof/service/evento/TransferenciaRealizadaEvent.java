package one.digitalinnovation.gof.service.evento;

import one.digitalinnovation.gof.model.Transferencia;

public class TransferenciaRealizadaEvent {

	private final Transferencia transferencia;

	public TransferenciaRealizadaEvent(Transferencia transferencia) {
		this.transferencia = transferencia;
	}

	public Transferencia getTransferencia() {
		return transferencia;
	}

}
