package com.cloudtech.biblioteca;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class BibliotecaApplicationTests {
	private static final String LIVRO_NOVO = """
			{"titulo":"Banco de Dados para Iniciantes","autor":"Maria Souza","editora":"EduTech",
			"ano":2023,"categoria":"Informática","status":"Disponível"}
			""";
	private static final String LIVRO_ALTERADO = """
			{"titulo":"Banco de Dados Essencial","autor":"Maria Souza","editora":"EduTech",
			"ano":2024,"categoria":"Banco de Dados","status":"Emprestado"}
			""";

	@TempDir
	static Path pasta;

	@Autowired
	private MockMvc mockMvc;

	@DynamicPropertySource
	static void usarArquivoTemporario(DynamicPropertyRegistry registry) {
		registry.add("biblioteca.arquivo", () -> pasta.resolve("livros.json").toString());
	}

	@Test
	@DisplayName("1. GET / retorna 200 e boas-vindas")
	void deveExibirPaginaInicial() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mensagem").value(
						"Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
	}

	@Test
	@DisplayName("2. GET /livros retorna 200 e a lista de livros")
	void deveListarLivros() throws Exception {
		mockMvc.perform(get("/livros"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[*].titulo", hasItem("Introdução à Programação")));
	}

	@Test
	@DisplayName("3. POST /livros/cadastrar retorna 201 e o livro passa a ser listado")
	void deveCadastrarLivro() throws Exception {
		String localizacao = cadastrar(LIVRO_NOVO)
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", matchesPattern("/livros/\\d+")))
				.andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
				.andReturn().getResponse().getHeader("Location");
		int id = Integer.parseInt(localizacao.substring("/livros/".length()));

		mockMvc.perform(get("/livros")).andExpect(jsonPath("$[*].id", hasItem(id)));
	}

	@Test
	@DisplayName("4. GET /livros/{id} retorna os dados do livro")
	void deveConsultarLivroPorId() throws Exception {
		mockMvc.perform(get("/livros/{id}", 2))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.titulo").value("Redes de Computadores"))
				.andExpect(jsonPath("$.autor").value("Carlos Mendes"))
				.andExpect(jsonPath("$.editora").value("Net Books"))
				.andExpect(jsonPath("$.ano").value(2021))
				.andExpect(jsonPath("$.categoria").value("Redes"))
				.andExpect(jsonPath("$.status").value("Disponível"));
	}

	@Test
	@DisplayName("5. PUT /livros/alterar/{id} retorna 200 e grava a alteração")
	void deveAtualizarLivro() throws Exception {
		String localizacao = cadastrar(LIVRO_NOVO).andReturn().getResponse().getHeader("Location");
		String id = localizacao.substring("/livros/".length());

		mockMvc.perform(put("/livros/alterar/{id}", id)
						.contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
				.andExpect(status().isOk());

		mockMvc.perform(get(localizacao))
				.andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
				.andExpect(jsonPath("$.ano").value(2024))
				.andExpect(jsonPath("$.categoria").value("Banco de Dados"))
				.andExpect(jsonPath("$.status").value("Emprestado"));
	}

	@Test
	@DisplayName("6. GET de ID inexistente retorna 404")
	void deveRetornar404AoConsultarLivroInexistente() throws Exception {
		mockMvc.perform(get("/livros/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensagem").value("Livro não encontrado"));
	}

	@Test
	@DisplayName("7. GET /documentacao retorna os endpoints")
	void deveDocumentarOsEndpoints() throws Exception {
		mockMvc.perform(get("/documentacao"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.endpoints", contains("/", "/livros", "/livros/cadastrar",
						"/livros/alterar/{id}", "/livros/{id}", "/documentacao")));
	}

	@Test
	@DisplayName("PUT de ID inexistente retorna 404")
	void deveRetornar404AoAlterarLivroInexistente() throws Exception {
		mockMvc.perform(put("/livros/alterar/999999")
						.contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Campos vazios retornam 400")
	void deveRejeitarCamposVazios() throws Exception {
		cadastrar("{\"titulo\":\"\",\"autor\":\"\",\"editora\":\"\",\"ano\":2023,\"categoria\":\"\",\"status\":\"\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.titulo").value("O título é obrigatório"));
	}

	@Test
	@DisplayName("Status diferente de Disponível/Emprestado retorna 400")
	void deveRejeitarStatusInvalido() throws Exception {
		cadastrar(LIVRO_NOVO.replace("Disponível", "Perdido"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.status").value("O status deve ser Disponível ou Emprestado"));
	}

	@Test
	@DisplayName("Ano ausente retorna 400")
	void deveRejeitarAnoAusente() throws Exception {
		cadastrar(LIVRO_NOVO.replace("\"ano\":2023,", ""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.ano").value("O ano é obrigatório"));
	}

	@Test
	@DisplayName("Abrir endpoints de POST/PUT no navegador (GET) retorna 405 em JSON")
	void deveInformarMetodoCorreto() throws Exception {
		mockMvc.perform(get("/livros/cadastrar").accept(MediaType.TEXT_HTML, MediaType.ALL))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(header().string("Allow", "POST"))
				.andExpect(jsonPath("$.mensagem").value("Método GET não permitido neste endpoint. Use: POST"));
		mockMvc.perform(get("/livros/alterar/1").accept(MediaType.TEXT_HTML, MediaType.ALL))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(header().string("Allow", "PUT"));
	}

	@Test
	@DisplayName("JSON malformado ou ID inválido retorna 400 com mensagem")
	void deveRejeitarJsonOuIdInvalido() throws Exception {
		cadastrar("{").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou JSON inválido"));
		mockMvc.perform(put("/livros/alterar/abc")
						.contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensagem").value("O ID informado é inválido"));
	}

	@Test
	@DisplayName("Endpoint inexistente retorna 404 com mensagem")
	void deveInformarEndpointInexistente() throws Exception {
		mockMvc.perform(get("/livros/abc"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensagem").value("Endpoint não encontrado. Consulte /documentacao"));
	}

	private ResultActions cadastrar(String json) throws Exception {
		return mockMvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(json));
	}
}
