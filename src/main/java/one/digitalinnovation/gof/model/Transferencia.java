package one.digitalinnovation.gof.model;

import java.math.BigDecimal;

/**
 * Dados de uma transferência já com as contas carregadas e a tarifa calculada.
 */
public class Transferencia {

	private final Conta origem;
	private final Conta destino;
	private final TipoTransferencia tipo;
	private final BigDecimal valor;
	private final BigDecimal tarifa;

	public Transferencia(Conta origem, Conta destino, TipoTransferencia tipo, BigDecimal valor, BigDecimal tarifa) {
		this.origem = origem;
		this.destino = destino;
		this.tipo = tipo;
		this.valor = valor;
		this.tarifa = tarifa;
	}

	public Conta getOrigem() {
		return origem;
	}

	public Conta getDestino() {
		return destino;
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

	public BigDecimal getTotal() {
		return valor.add(tarifa);
	}

}
