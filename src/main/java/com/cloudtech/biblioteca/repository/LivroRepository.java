package com.cloudtech.biblioteca.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.cloudtech.biblioteca.model.Livro;

@Repository
public class LivroRepository {
	private final ConcurrentSkipListMap<Long, Livro> livros = new ConcurrentSkipListMap<>();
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
		return livros.values().stream().toList();
	}

	public Optional<Livro> buscarPorId(Long id) {
		return Optional.ofNullable(livros.get(id));
	}

	public Livro salvar(Livro livro) {
		long id = livro.id();
		if (id == 0) {
			id = proximoId.getAndIncrement();
		}
		Livro livroSalvo = new Livro(id, livro.titulo(), livro.autor(), livro.editora(), livro.ano(),
				livro.categoria(), livro.status());
		livros.put(id, livroSalvo);
		return livroSalvo;
	}
}