package one.digitalinnovation.gof.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import one.digitalinnovation.gof.exception.NaoEncontradoException;
import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Conta;
import one.digitalinnovation.gof.model.ContaRepository;
import one.digitalinnovation.gof.model.Movimentacao;
import one.digitalinnovation.gof.model.MovimentacaoRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ContaService;

@Service
public class ContaServiceImpl implements ContaService {

	@Autowired
	private ContaRepository contaRepository;
	@Autowired
	private MovimentacaoRepository movimentacaoRepository;
	@Autowired
	private ClienteService clienteService;

	@Override
	@Transactional
	public Conta abrir(Long clienteId, BigDecimal saldoInicial) {
		if (clienteId == null) {
			throw new RegraNegocioException("Informe o cliente da conta");
		}
		BigDecimal saldo = saldoInicial == null ? BigDecimal.ZERO : saldoInicial;
		if (saldo.signum() < 0 || !Dinheiro.cabeNoBanco(saldo)) {
			throw new RegraNegocioException("Saldo inicial inválido");
		}

		Conta conta = new Conta();
		conta.setCliente(clienteService.buscarPorId(clienteId));
		conta.setSaldo(saldo);
		contaRepository.save(conta);

		if (saldo.signum() > 0) {
			movimentacaoRepository.save(new Movimentacao(conta.getId(), "Saldo inicial", saldo));
		}
		return conta;
	}

	@Override
	public Conta buscarPorId(Long id) {
		return contaRepository.findById(id)
				.orElseThrow(() -> new NaoEncontradoException("Conta " + id + " não encontrada"));
	}

	@Override
	public List<Movimentacao> buscarExtrato(Long id) {
		buscarPorId(id);
		return movimentacaoRepository.findByContaIdOrderByIdAsc(id);
	}

}
