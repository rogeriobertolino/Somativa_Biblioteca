package com.cloudtech.biblioteca.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.cloudtech.biblioteca.model.Livro;

@Repository
public class LivroRepository {
	private final ConcurrentHashMap<Long, Livro> livros = new ConcurrentHashMap<>();
	private final AtomicLong proximoId = new AtomicLong(1);

	public LivroRepository() {
		adicionarExemplo("Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia");
		adicionarExemplo("Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes");
	}

	private void adicionarExemplo(String titulo, String autor, String editora, int ano, String categoria) {
		long id = proximoId.getAndIncrement();
		livros.put(id, new Livro(id, titulo, autor, editora, ano, categoria, "Disponível"));
	}

	public List<Livro> listar() {
		return livros.values().stream()
				.sorted(Comparator.comparingLong(livro -> livro.id().longValue()))
				.toList();
	}

	public Optional<Livro> buscarPorId(Long id) {
		return Optional.ofNullable(livros.get(id));
	}

	public Livro salvar(Livro livro) {
		long id = livro.id() == null ? proximoId.getAndIncrement() : livro.id().longValue();
		Livro livroSalvo = new Livro(id, livro.titulo(), livro.autor(), livro.editora(), livro.ano(),
				livro.categoria(), livro.status());
		livros.put(id, livroSalvo);
		return livroSalvo;
	}
}