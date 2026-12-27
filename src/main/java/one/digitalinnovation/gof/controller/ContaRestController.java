package one.digitalinnovation.gof.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.gof.model.Conta;
import one.digitalinnovation.gof.model.Movimentacao;
import one.digitalinnovation.gof.service.ContaService;

@RestController
@RequestMapping("contas")
public class ContaRestController {

	@Autowired
	private ContaService contaService;

	@PostMapping
	public ResponseEntity<Conta> abrir(@RequestBody ContaRequest request) {
		return ResponseEntity.ok(contaService.abrir(request.getClienteId(), request.getSaldoInicial()));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Conta> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(contaService.buscarPorId(id));
	}

	@GetMapping("/{id}/extrato")
	public ResponseEntity<List<Movimentacao>> buscarExtrato(@PathVariable Long id) {
		return ResponseEntity.ok(contaService.buscarExtrato(id));
	}

}
