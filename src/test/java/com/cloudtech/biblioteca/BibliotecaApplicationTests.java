package com.cloudtech.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BibliotecaApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void deveExibirMensagemDeBoasVindas() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mensagem").value(
						"Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
	}

	@Test
	void deveDocumentarOsEndpoints() throws Exception {
		mockMvc.perform(get("/documentacao"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.endpoints.length()").value(6))
				.andExpect(jsonPath("$.endpoints[0]").value("/"))
				.andExpect(jsonPath("$.endpoints[5]").value("/documentacao"));
	}

	@Test
	void deveCadastrarConsultarListarEAlterarLivro() throws Exception {
		String livroNovo = """
				{"titulo":"Banco de Dados para Iniciantes","autor":"Maria Souza","editora":"EduTech",
				"ano":2023,"categoria":"Informática","status":"Disponível"}
				""";

		MvcResult cadastro = mockMvc.perform(post("/livros/cadastrar")
					.contentType(MediaType.APPLICATION_JSON)
					.content(livroNovo))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
				.andReturn();

		String localizacao = cadastro.getResponse().getHeader("Location");
		long id = Long.parseLong(localizacao.substring(localizacao.lastIndexOf('/') + 1));

		mockMvc.perform(get("/livros"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id == " + id + ")].titulo").value("Banco de Dados para Iniciantes"));

		mockMvc.perform(get("/livros/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.categoria").value("Informática"));

		String livroAtualizado = """
				{"titulo":"Banco de Dados Essencial","autor":"Maria Souza","editora":"EduTech",
				"ano":2024,"categoria":"Banco de Dados","status":"Emprestado"}
				""";

		mockMvc.perform(put("/livros/alterar/{id}", id)
					.contentType(MediaType.APPLICATION_JSON)
					.content(livroAtualizado))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
				.andExpect(jsonPath("$.status").value("Emprestado"));
	}

	@Test
	void deveRetornar404ParaLivroInexistente() throws Exception {
		mockMvc.perform(get("/livros/999999"))
			.andExpect(status().isNotFound());
	}

	@Test
	void deveRejeitarCadastroComCamposObrigatoriosVazios() throws Exception {
		mockMvc.perform(post("/livros/cadastrar")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"titulo\":\"\",\"autor\":\"\",\"editora\":\"\",\"ano\":2023,\"categoria\":\"\",\"status\":\"\"}"))
				.andExpect(status().isBadRequest());
	}
}