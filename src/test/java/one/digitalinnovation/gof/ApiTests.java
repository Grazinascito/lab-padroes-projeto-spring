package one.digitalinnovation.gof;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.Conta;
import one.digitalinnovation.gof.model.ContaRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.model.MovimentacaoRepository;
import one.digitalinnovation.gof.service.ViaCepService;
import one.digitalinnovation.gof.service.evento.ExtratoListener;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private ClienteRepository clienteRepository;
	@Autowired
	private ContaRepository contaRepository;
	@Autowired
	private EnderecoRepository enderecoRepository;
	@Autowired
	private MovimentacaoRepository movimentacaoRepository;
	@SpyBean
	private ExtratoListener extratoListener;
	// Os testes não dependem do ViaCEP estar no ar.
	@MockBean
	private ViaCepService viaCepService;

	private Cliente cliente;
	private Conta origem;
	private Conta destino;

	@BeforeEach
	void preparar() {
		movimentacaoRepository.deleteAll();
		contaRepository.deleteAll();
		clienteRepository.deleteAll();
		enderecoRepository.deleteAll();

		Endereco endereco = new Endereco();
		endereco.setCep("01001-000");
		endereco.setLocalidade("São Paulo");
		when(viaCepService.consultarCep(anyString())).thenReturn(endereco);

		cliente = new Cliente();
		cliente.setNome("Ana");
		cliente = clienteRepository.save(cliente);
		origem = novaConta("1000.00");
		destino = novaConta("0.00");
	}

	@Test
	void pixMoveOValorSemTarifa() throws Exception {
		transferir("PIX", "300.00").andExpect(status().isOk())
				.andExpect(jsonPath("$.tarifa").value(0))
				.andExpect(jsonPath("$.saldoOrigem").value(700.0));
		conferirSaldo(origem, 700.0);
		conferirSaldo(destino, 300.0);
	}

	@Test
	void tedDescontaATarifaDaOrigemEApareceNoExtrato() throws Exception {
		transferir("TED", "300.00").andExpect(status().isOk()).andExpect(jsonPath("$.tarifa").value(3.0));
		conferirSaldo(origem, 697.0);
		conferirSaldo(destino, 300.0);

		mvc.perform(get("/contas/{id}/extrato", origem.getId()))
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].valor").value(-300.0))
				.andExpect(jsonPath("$[1].descricao").value("Tarifa TED"))
				.andExpect(jsonPath("$[1].valor").value(-3.0));
		mvc.perform(get("/contas/{id}/extrato", destino.getId()))
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].valor").value(300.0));
	}

	@Test
	void saldoPrecisaCobrirATarifa() throws Exception {
		transferir("TED", "1000.00").andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.erro").value("Saldo insuficiente"));
		transferir("PIX", "1000.00").andExpect(status().isOk());
	}

	@Test
	void recusaValorAcimaDoLimite() throws Exception {
		transferir("PIX", "5000.01").andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.erro").value("O limite por transferência é de R$ 5.000,00"));
	}

	@Test
	void recusaMesmaConta() throws Exception {
		destino = origem;
		transferir("PIX", "10.00").andExpect(status().isUnprocessableEntity());
		conferirSaldo(origem, 1000.0);
	}

	@Test
	void recusaDadosInvalidos() throws Exception {
		transferir("PIX", "0").andExpect(status().isUnprocessableEntity());
		transferir("PIX", "-10").andExpect(status().isUnprocessableEntity());
		transferir("PIX", "0.001").andExpect(status().isUnprocessableEntity());
		transferir("DOC", "10").andExpect(status().isBadRequest());
		enviar("/transferencias", "{}").andExpect(status().isUnprocessableEntity());
		conferirSaldo(origem, 1000.0);
	}

	@Test
	void desfazATransferenciaQuandoOExtratoFalha() {
		doThrow(new IllegalStateException("falha no extrato")).when(extratoListener).registrar(any());
		assertThrows(Exception.class, () -> transferir("PIX", "300.00"));
		conferirSaldoNoBanco(origem, "1000.00");
		conferirSaldoNoBanco(destino, "0.00");
	}

	@Test
	void naoSobrescreveContaAlteradaPorOutraOperacao() {
		Conta primeira = contaRepository.findById(origem.getId()).get();
		Conta segunda = contaRepository.findById(origem.getId()).get();
		primeira.setSaldo(new BigDecimal("900.00"));
		contaRepository.save(primeira);
		segunda.setSaldo(new BigDecimal("800.00"));
		assertThrows(OptimisticLockingFailureException.class, () -> contaRepository.save(segunda));
	}

	@Test
	void retorna409QuandoOBancoNaoConsegueTravarAConta() throws Exception {
		doThrow(new CannotAcquireLockException("deadlock")).when(extratoListener).registrar(any());
		transferir("PIX", "10.00").andExpect(status().isConflict());
		conferirSaldo(origem, 1000.0);
	}

	@Test
	void recusaNumerosQueNaoCabemNoBanco() throws Exception {
		transferir("TED", "1e16000000").andExpect(status().isUnprocessableEntity())
				.andExpect(jsonPath("$.erro").value("Valor inválido"));
		enviar("/contas", "{\"clienteId\":" + cliente.getId() + ",\"saldoInicial\":100000000000000000000}")
				.andExpect(status().isUnprocessableEntity());
	}

	@Test
	void inserirNaoSobrescreveClienteExistente() throws Exception {
		enviar("/clientes", "{\"id\":" + cliente.getId() + ",\"nome\":\"Outro\",\"endereco\":{\"cep\":\"01001000\"}}")
				.andExpect(status().isOk());
		mvc.perform(get("/clientes/{id}", cliente.getId())).andExpect(jsonPath("$.nome").value("Ana"));
	}

	@Test
	void abreContaComSaldoInicialNoExtrato() throws Exception {
		enviar("/contas", "{\"clienteId\":" + cliente.getId() + ",\"saldoInicial\":50}").andExpect(status().isOk())
				.andExpect(jsonPath("$.saldo").value(50))
				.andExpect(jsonPath("$.versao").doesNotExist());
		enviar("/contas", "{\"clienteId\":" + cliente.getId() + ",\"saldoInicial\":-1}")
				.andExpect(status().isUnprocessableEntity());
		enviar("/contas", "{\"clienteId\":999999}").andExpect(status().isNotFound());
	}

	@Test
	void contaInexistenteRetorna404() throws Exception {
		mvc.perform(get("/contas/999999")).andExpect(status().isNotFound());
		mvc.perform(get("/contas/999999/extrato")).andExpect(status().isNotFound());
	}

	@Test
	void consultaOViaCepUmaVezPorCep() throws Exception {
		String corpo = "{\"nome\":\"Bia\",\"endereco\":{\"cep\":\"01001000\"}}";
		enviar("/clientes", corpo).andExpect(status().isOk())
				.andExpect(jsonPath("$.endereco.localidade").value("São Paulo"));
		enviar("/clientes", corpo).andExpect(status().isOk());
		verify(viaCepService, times(1)).consultarCep(anyString());
	}

	@Test
	void recusaCepInvalidoOuInexistente() throws Exception {
		enviar("/clientes", "{\"nome\":\"Bia\"}").andExpect(status().isUnprocessableEntity());
		enviar("/clientes", "{\"nome\":\"Bia\",\"endereco\":{\"cep\":\"123\"}}")
				.andExpect(status().isUnprocessableEntity());
		when(viaCepService.consultarCep(anyString())).thenReturn(new Endereco());
		enviar("/clientes", "{\"nome\":\"Bia\",\"endereco\":{\"cep\":\"99999999\"}}")
				.andExpect(status().isUnprocessableEntity());
	}

	@Test
	void atualizarMantemOMesmoCliente() throws Exception {
		String corpo = "{\"nome\":\"Ana Maria\",\"endereco\":{\"cep\":\"01001000\"}}";
		mvc.perform(put("/clientes/{id}", cliente.getId()).contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isOk());
		mvc.perform(get("/clientes")).andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].nome").value("Ana Maria"));
		mvc.perform(put("/clientes/999999").contentType(MediaType.APPLICATION_JSON).content(corpo))
				.andExpect(status().isNotFound());
	}

	@Test
	void naoRemoveClienteComConta() throws Exception {
		mvc.perform(delete("/clientes/{id}", cliente.getId())).andExpect(status().isUnprocessableEntity());
		contaRepository.deleteAll();
		mvc.perform(delete("/clientes/{id}", cliente.getId())).andExpect(status().isOk());
		mvc.perform(delete("/clientes/{id}", cliente.getId())).andExpect(status().isNotFound());
	}

	private Conta novaConta(String saldo) {
		Conta conta = new Conta();
		conta.setCliente(cliente);
		conta.setSaldo(new BigDecimal(saldo));
		return contaRepository.save(conta);
	}

	private ResultActions transferir(String tipo, String valor) throws Exception {
		return enviar("/transferencias", String.format("{\"origemId\":%d,\"destinoId\":%d,\"tipo\":\"%s\",\"valor\":%s}",
				origem.getId(), destino.getId(), tipo, valor));
	}

	private ResultActions enviar(String url, String corpo) throws Exception {
		return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private void conferirSaldo(Conta conta, double saldo) throws Exception {
		mvc.perform(get("/contas/{id}", conta.getId())).andExpect(jsonPath("$.saldo").value(saldo));
	}

	private void conferirSaldoNoBanco(Conta conta, String saldo) {
		BigDecimal atual = contaRepository.findById(conta.getId()).get().getSaldo();
		assertEquals(new BigDecimal(saldo), atual);
	}

}
