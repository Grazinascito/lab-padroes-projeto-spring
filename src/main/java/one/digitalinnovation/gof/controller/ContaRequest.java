package one.digitalinnovation.gof.controller;

import java.math.BigDecimal;

public class ContaRequest {

	private Long clienteId;
	private BigDecimal saldoInicial;

	public Long getClienteId() {
		return clienteId;
	}

	public void setClienteId(Long clienteId) {
		this.clienteId = clienteId;
	}

	public BigDecimal getSaldoInicial() {
		return saldoInicial;
	}

	public void setSaldoInicial(BigDecimal saldoInicial) {
		this.saldoInicial = saldoInicial;
	}

}
