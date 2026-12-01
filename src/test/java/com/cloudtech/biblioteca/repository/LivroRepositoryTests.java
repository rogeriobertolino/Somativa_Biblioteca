package com.cloudtech.biblioteca.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.cloudtech.biblioteca.model.Livro;

import tools.jackson.databind.json.JsonMapper;

class LivroRepositoryTests {

	@Test
	void deveManterOsLivrosNoArquivoAposReiniciar(@TempDir Path pasta) {
		JsonMapper mapper = JsonMapper.builder().build();
		String arquivo = pasta.resolve("dados/livros.json").toString();

		Livro salvo = new LivroRepository(mapper, arquivo)
				.salvar(new Livro(0, "Programação Avançada", "Ana", "Editora", 2025, "Tecnologia", "Disponível"));

		LivroRepository reiniciado = new LivroRepository(mapper, arquivo);
		assertThat(reiniciado.listar()).hasSize(3);
		assertThat(reiniciado.buscarPorId(salvo.id())).contains(salvo);
		assertThat(reiniciado.salvar(new Livro(0, "Outro", "Ana", "Editora", 2025, "Tecnologia", "Emprestado")).id())
				.isEqualTo(salvo.id() + 1);
	}
}
