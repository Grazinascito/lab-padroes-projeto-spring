package one.digitalinnovation.gof.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.gof.service.TransferenciaService;

@RestController
@RequestMapping("transferencias")
public class TransferenciaRestController {

	@Autowired
	private TransferenciaService transferenciaService;

	@PostMapping
	public ResponseEntity<TransferenciaResponse> transferir(@RequestBody TransferenciaRequest request) {
		return ResponseEntity.ok(new TransferenciaResponse(transferenciaService.transferir(request.getOrigemId(),
				request.getDestinoId(), request.getTipo(), request.getValor())));
	}

}
