package com.cloudtech.biblioteca.exception;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, String>> tratarStatus(ResponseStatusException ex) {
		String mensagem = ex.getReason() != null ? ex.getReason() : "Erro ao processar a requisição";
		return ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensagem", mensagem));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, Object> tratarValidacao(MethodArgumentNotValidException ex) {
		Map<String, String> erros = new TreeMap<>();
		ex.getFieldErrors().forEach(erro -> erros.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
		return Map.of("mensagem", "Dados inválidos", "erros", erros);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<Map<String, String>> tratarMetodo(HttpRequestMethodNotSupportedException ex) {
		String permitidos = String.join(", ", ex.getSupportedMethods() != null ? ex.getSupportedMethods() : new String[0]);
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(ex.getHeaders()).body(Map.of("mensagem",
				"Método " + ex.getMethod() + " não permitido neste endpoint. Use: " + permitidos));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> tratarJson(HttpMessageNotReadableException ex) {
		return Map.of("mensagem", "Corpo da requisição ausente ou JSON inválido");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> tratarId(MethodArgumentTypeMismatchException ex) {
		return Map.of("mensagem", "O ID informado é inválido");
	}

	@ExceptionHandler(NoResourceFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> tratarEndpoint(NoResourceFoundException ex) {
		return Map.of("mensagem", "Endpoint não encontrado. Consulte /documentacao");
	}
}
