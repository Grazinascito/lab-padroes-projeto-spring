package one.digitalinnovation.gof.controller;

import java.math.BigDecimal;

import one.digitalinnovation.gof.model.TipoTransferencia;

public class TransferenciaRequest {

	private Long origemId;
	private Long destinoId;
	private TipoTransferencia tipo;
	private BigDecimal valor;

	public Long getOrigemId() {
		return origemId;
	}

	public void setOrigemId(Long origemId) {
		this.origemId = origemId;
	}

	public Long getDestinoId() {
		return destinoId;
	}

	public void setDestinoId(Long destinoId) {
		this.destinoId = destinoId;
	}

	public TipoTransferencia getTipo() {
		return tipo;
	}

	public void setTipo(TipoTransferencia tipo) {
		this.tipo = tipo;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

}
