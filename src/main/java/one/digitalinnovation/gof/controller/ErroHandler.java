package one.digitalinnovation.gof.controller;

import java.util.Map;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import one.digitalinnovation.gof.exception.NaoEncontradoException;
import one.digitalinnovation.gof.exception.RegraNegocioException;

@RestControllerAdvice
public class ErroHandler {

	@ExceptionHandler(NaoEncontradoException.class)
	public ResponseEntity<Map<String, String>> naoEncontrado(NaoEncontradoException e) {
		return resposta(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(RegraNegocioException.class)
	public ResponseEntity<Map<String, String>> regraNegocio(RegraNegocioException e) {
		return resposta(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
	}

	@ExceptionHandler(ConcurrencyFailureException.class)
	public ResponseEntity<Map<String, String>> operacaoSimultanea(ConcurrencyFailureException e) {
		return resposta(HttpStatus.CONFLICT, "A conta está sendo usada por outra operação, tente de novo");
	}

	private ResponseEntity<Map<String, String>> resposta(HttpStatus status, String mensagem) {
		return ResponseEntity.status(status).body(Map.of("erro", mensagem));
	}

}
