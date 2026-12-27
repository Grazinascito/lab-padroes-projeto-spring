package one.digitalinnovation.gof.controller;

import java.math.BigDecimal;

import one.digitalinnovation.gof.model.TipoTransferencia;
import one.digitalinnovation.gof.model.Transferencia;

/**
 * Resposta para quem enviou. Não inclui o saldo nem os dados de quem recebeu.
 */
public class TransferenciaResponse {

	private final TipoTransferencia tipo;
	private final BigDecimal valor;
	private final BigDecimal tarifa;
	private final BigDecimal saldoOrigem;

	public TransferenciaResponse(Transferencia transferencia) {
		this.tipo = transferencia.getTipo();
		this.valor = transferencia.getValor();
		this.tarifa = transferencia.getTarifa();
		this.saldoOrigem = transferencia.getOrigem().getSaldo();
	}

	public TipoTransferencia getTipo() {
		return tipo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public BigDecimal getTarifa() {
		return tarifa;
	}

	public BigDecimal getSaldoOrigem() {
		return saldoOrigem;
	}

}
