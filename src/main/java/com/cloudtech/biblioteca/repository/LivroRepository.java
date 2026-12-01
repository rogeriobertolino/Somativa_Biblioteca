package com.cloudtech.biblioteca.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.cloudtech.biblioteca.model.Livro;

import tools.jackson.databind.json.JsonMapper;

/** Mantém o acervo em memória e o persiste em um arquivo JSON. */
@Repository
public class LivroRepository {
	private final TreeMap<Long, Livro> livros = new TreeMap<>();
	private final JsonMapper mapper;
	private final Path arquivo;

	public LivroRepository(JsonMapper mapper, @Value("${biblioteca.arquivo}") String arquivo) {
		this.mapper = mapper;
		this.arquivo = Path.of(arquivo).toAbsolutePath();
		carregar();
	}

	public synchronized List<Livro> listar() {
		return List.copyOf(livros.values());
	}

	public synchronized Optional<Livro> buscarPorId(Long id) {
		return Optional.ofNullable(livros.get(id));
	}

	/** Salva o livro; o id 0 indica um livro novo, que recebe o próximo id livre. */
	public synchronized Livro salvar(Livro livro) {
		long id = livro.id() != 0 ? livro.id() : proximoId();
		Livro livroSalvo = new Livro(id, livro.titulo(), livro.autor(), livro.editora(), livro.ano(),
				livro.categoria(), livro.status());

		// Grava antes de alterar a memória: se a escrita falhar, os dois continuam iguais.
		TreeMap<Long, Livro> atualizados = new TreeMap<>(livros);
		atualizados.put(id, livroSalvo);
		gravar(List.copyOf(atualizados.values()));
		livros.put(id, livroSalvo);
		return livroSalvo;
	}

	private long proximoId() {
		return livros.isEmpty() ? 1 : livros.lastKey() + 1;
	}

	private void carregar() {
		if (Files.exists(arquivo)) {
			for (Livro livro : mapper.readValue(arquivo.toFile(), Livro[].class)) {
				livros.put(livro.id(), livro);
			}
			return;
		}
		salvar(new Livro(0, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"));
		salvar(new Livro(0, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
	}

	private void gravar(List<Livro> conteudo) {
		try {
			Files.createDirectories(arquivo.getParent());
			Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
			Files.write(temporario, mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(conteudo));
			Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			throw new UncheckedIOException("Não foi possível gravar o acervo em " + arquivo, ex);
		}
	}
}
