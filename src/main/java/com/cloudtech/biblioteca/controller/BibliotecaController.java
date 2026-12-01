package com.cloudtech.biblioteca.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cloudtech.biblioteca.model.Livro;
import com.cloudtech.biblioteca.model.LivroRequest;
import com.cloudtech.biblioteca.service.LivroService;

@RestController
public class BibliotecaController {
	private final LivroService service;

	public BibliotecaController(LivroService service) {
		this.service = service;
	}

	@GetMapping("/")
	public Map<String, String> inicio() {
		return Map.of("mensagem", "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions");
	}

	@GetMapping("/livros")
	public List<Livro> listarLivros() {
		return service.listar();
	}

	@PostMapping("/livros/cadastrar")
	public ResponseEntity<Livro> cadastrarLivro(@Valid @RequestBody LivroRequest request) {
		Livro livro = service.cadastrar(request);
		return ResponseEntity.created(URI.create("/livros/" + livro.id())).body(livro);
	}

	@PutMapping("/livros/alterar/{id}")
	public Livro alterarLivro(@PathVariable Long id, @Valid @RequestBody LivroRequest request) {
		return service.alterar(id, request);
	}

	// Aceita somente números, para não confundir /livros/cadastrar com um ID.
	@GetMapping("/livros/{id:[0-9]+}")
	public Livro buscarLivro(@PathVariable Long id) {
		return service.buscarPorId(id);
	}

	@GetMapping("/documentacao")
	public Map<String, List<String>> documentacao() {
		return Map.of("endpoints", List.of(
				"/",
				"/livros",
				"/livros/cadastrar",
				"/livros/alterar/{id}",
				"/livros/{id}",
				"/documentacao"));
	}
}