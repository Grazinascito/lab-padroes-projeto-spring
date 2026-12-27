package one.digitalinnovation.gof.service.evento;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.Movimentacao;
import one.digitalinnovation.gof.model.MovimentacaoRepository;
import one.digitalinnovation.gof.model.Transferencia;

/**
 * <b>Observer</b>: é avisado pelo Spring quando uma transferência acontece e
 * registra o extrato das duas contas. O aviso é síncrono, então se o extrato
 * falhar a transferência também é desfeita.
 */
@Component
public class ExtratoListener {

	@Autowired
	private MovimentacaoRepository movimentacaoRepository;

	@EventListener
	public void registrar(TransferenciaRealizadaEvent evento) {
		Transferencia transferencia = evento.getTransferencia();
		Long origem = transferencia.getOrigem().getId();
		Long destino = transferencia.getDestino().getId();
		String tipo = transferencia.getTipo().name();
		BigDecimal valor = transferencia.getValor();
		BigDecimal tarifa = transferencia.getTarifa();

		movimentacaoRepository.save(new Movimentacao(origem, "Envio de " + tipo + " para a conta " + destino, valor.negate()));
		if (tarifa.signum() > 0) {
			movimentacaoRepository.save(new Movimentacao(origem, "Tarifa " + tipo, tarifa.negate()));
		}
		movimentacaoRepository.save(new Movimentacao(destino, "Recebimento de " + tipo + " da conta " + origem, valor));
	}

}
