package one.digitalinnovation.gof.service.tarifa;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.TipoTransferencia;

@Component
public class TarifaPix implements TarifaStrategy {

	@Override
	public TipoTransferencia getTipo() {
		return TipoTransferencia.PIX;
	}

	@Override
	public BigDecimal calcular(BigDecimal valor) {
		return BigDecimal.ZERO;
	}

}
