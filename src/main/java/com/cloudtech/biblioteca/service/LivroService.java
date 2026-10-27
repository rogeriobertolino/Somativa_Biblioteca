package com.cloudtech.biblioteca.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cloudtech.biblioteca.model.Livro;
import com.cloudtech.biblioteca.model.LivroRequest;
import com.cloudtech.biblioteca.repository.LivroRepository;

@Service
public class LivroService {
	private final LivroRepository repository;

	public LivroService(LivroRepository repository) {
		this.repository = repository;
	}

	public List<Livro> listar() {
		return repository.listar();
	}

	public Livro buscarPorId(Long id) {
		return repository.buscarPorId(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
	}

	public Livro cadastrar(LivroRequest request) {
		return repository.salvar(request.paraLivro(null));
	}

	public Livro alterar(Long id, LivroRequest request) {
		if (repository.buscarPorId(id).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado");
		}
		return repository.salvar(request.paraLivro(id));
	}
}