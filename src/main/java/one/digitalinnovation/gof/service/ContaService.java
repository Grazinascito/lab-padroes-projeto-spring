package one.digitalinnovation.gof.service;

import java.math.BigDecimal;
import java.util.List;

import one.digitalinnovation.gof.model.Conta;
import one.digitalinnovation.gof.model.Movimentacao;

public interface ContaService {

	Conta abrir(Long clienteId, BigDecimal saldoInicial);

	Conta buscarPorId(Long id);

	List<Movimentacao> buscarExtrato(Long id);

}
