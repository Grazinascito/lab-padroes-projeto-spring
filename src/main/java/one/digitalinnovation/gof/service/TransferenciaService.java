package one.digitalinnovation.gof.service;

import java.math.BigDecimal;

import one.digitalinnovation.gof.model.TipoTransferencia;
import one.digitalinnovation.gof.model.Transferencia;

public interface TransferenciaService {

	Transferencia transferir(Long origemId, Long destinoId, TipoTransferencia tipo, BigDecimal valor);

}
