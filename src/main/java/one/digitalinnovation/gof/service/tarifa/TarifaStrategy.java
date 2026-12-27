package one.digitalinnovation.gof.service.tarifa;

import java.math.BigDecimal;

import one.digitalinnovation.gof.model.TipoTransferencia;

/**
 * <b>Strategy</b> do cálculo de tarifa. Cada tipo de transferência tem a sua
 * implementação.
 */
public interface TarifaStrategy {

	TipoTransferencia getTipo();

	BigDecimal calcular(BigDecimal valor);

}
