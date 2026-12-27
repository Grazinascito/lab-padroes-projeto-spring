package one.digitalinnovation.gof.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Conta;
import one.digitalinnovation.gof.model.ContaRepository;
import one.digitalinnovation.gof.model.TipoTransferencia;
import one.digitalinnovation.gof.model.Transferencia;
import one.digitalinnovation.gof.service.ContaService;
import one.digitalinnovation.gof.service.TransferenciaService;
import one.digitalinnovation.gof.service.evento.TransferenciaRealizadaEvent;
import one.digitalinnovation.gof.service.tarifa.TarifaStrategy;
import one.digitalinnovation.gof.service.validacao.ValidadorTransferencia;

/**
 * <b>Facade</b> da transferência: quem chama só informa as contas, o tipo e o
 * valor. Tarifa, validações, saldos e extrato ficam escondidos aqui.
 */
@Service
public class TransferenciaServiceImpl implements TransferenciaService {

	@Autowired
	private ContaService contaService;
	@Autowired
	private ContaRepository contaRepository;
	// O Spring injeta todas as implementações de TarifaStrategy.
	@Autowired
	private List<TarifaStrategy> tarifas;
	@Autowired
	private ValidadorTransferencia validador;
	@Autowired
	private ApplicationEventPublisher eventos;

	@Override
	@Transactional
	public Transferencia transferir(Long origemId, Long destinoId, TipoTransferencia tipo, BigDecimal valor) {
		if (origemId == null || destinoId == null || tipo == null || valor == null) {
			throw new RegraNegocioException("Informe origem, destino, tipo e valor");
		}
		if (valor.signum() <= 0 || !Dinheiro.cabeNoBanco(valor)) {
			throw new RegraNegocioException("Valor inválido");
		}

		Conta origem = contaService.buscarPorId(origemId);
		Conta destino = contaService.buscarPorId(destinoId);
		BigDecimal tarifa = buscarTarifa(tipo).calcular(valor);
		Transferencia transferencia = new Transferencia(origem, destino, tipo, valor, tarifa);

		validador.validar(transferencia);

		origem.setSaldo(origem.getSaldo().subtract(transferencia.getTotal()));
		destino.setSaldo(destino.getSaldo().add(valor));
		contaRepository.save(origem);
		contaRepository.save(destino);

		eventos.publishEvent(new TransferenciaRealizadaEvent(transferencia));
		return transferencia;
	}

	private TarifaStrategy buscarTarifa(TipoTransferencia tipo) {
		return tarifas.stream()
				.filter(tarifa -> tarifa.getTipo() == tipo)
				.findFirst()
				.orElseThrow(() -> new RegraNegocioException("Tipo de transferência sem tarifa: " + tipo));
	}

}
