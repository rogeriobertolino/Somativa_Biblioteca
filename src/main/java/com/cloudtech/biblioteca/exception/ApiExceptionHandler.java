package com.cloudtech.biblioteca.exception;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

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
}
