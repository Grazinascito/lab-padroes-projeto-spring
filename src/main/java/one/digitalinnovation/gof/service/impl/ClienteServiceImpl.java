package one.digitalinnovation.gof.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.exception.NaoEncontradoException;
import one.digitalinnovation.gof.exception.RegraNegocioException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.ContaRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ViaCepService;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, a qual pode ser
 * injetada pelo Spring (via {@link Autowired}). Com isso, como essa classe é um
 * {@link Service}, ela será tratada como um <b>Singleton</b>.
 * 
 * @author falvojr
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	// Singleton: Injetar os componentes do Spring com @Autowired.
	@Autowired
	private ClienteRepository clienteRepository;
	@Autowired
	private EnderecoRepository enderecoRepository;
	@Autowired
	private ContaRepository contaRepository;
	@Autowired
	private ViaCepService viaCepService;
	
	// Strategy: Implementar os métodos definidos na interface.
	// Facade: Abstrair integrações com subsistemas, provendo uma interface simples.

	@Override
	public Iterable<Cliente> buscarTodos() {
		// Buscar todos os Clientes.
		return clienteRepository.findAll();
	}

	@Override
	public Cliente buscarPorId(Long id) {
		// Buscar Cliente por ID.
		return clienteRepository.findById(id)
				.orElseThrow(() -> new NaoEncontradoException("Cliente " + id + " não encontrado"));
	}

	@Override
	public void inserir(Cliente cliente) {
		// Um cadastro novo não pode sobrescrever um Cliente existente.
		cliente.setId(null);
		salvarClienteComCep(cliente);
	}

	@Override
	public void atualizar(Long id, Cliente cliente) {
		buscarPorId(id);
		// O ID vem da URL. Sem isso, o JPA criaria um novo Cliente.
		cliente.setId(id);
		salvarClienteComCep(cliente);
	}

	@Override
	public void deletar(Long id) {
		buscarPorId(id);
		if (contaRepository.existsByClienteId(id)) {
			throw new RegraNegocioException("O cliente tem conta aberta e não pode ser removido");
		}
		// Deletar Cliente por ID.
		clienteRepository.deleteById(id);
	}

	private void salvarClienteComCep(Cliente cliente) {
		// Verificar se o Endereco do Cliente já existe (pelo CEP).
		String cep = formatarCep(cliente.getEndereco());
		Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
			// Caso não exista, integrar com o ViaCEP e persistir o retorno.
			Endereco novoEndereco = viaCepService.consultarCep(cep);
			// Para um CEP inexistente, o ViaCEP responde sem os dados do endereço.
			if (novoEndereco == null || novoEndereco.getCep() == null) {
				throw new RegraNegocioException("CEP " + cep + " não encontrado");
			}
			enderecoRepository.save(novoEndereco);
			return novoEndereco;
		});
		cliente.setEndereco(endereco);
		// Inserir Cliente, vinculando o Endereco (novo ou existente).
		clienteRepository.save(cliente);
	}

	// O ViaCEP devolve o CEP com hífen, e é assim que ele fica salvo no banco.
	private String formatarCep(Endereco endereco) {
		String cep = endereco == null || endereco.getCep() == null ? "" : endereco.getCep().replaceAll("\\D", "");
		if (cep.length() != 8) {
			throw new RegraNegocioException("Informe um CEP com 8 dígitos");
		}
		return cep.substring(0, 5) + "-" + cep.substring(5);
	}

}
