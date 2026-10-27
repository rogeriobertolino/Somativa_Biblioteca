package com.cloudtech.biblioteca.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LivroRequest(
		@NotBlank String titulo,
		@NotBlank String autor,
		@NotBlank String editora,
		@Min(0) @Max(9999) int ano,
		@NotBlank String categoria,
		@NotBlank String status) {
	public Livro paraLivro(Long id) {
		return new Livro(id, titulo, autor, editora, ano, categoria, status);
	}
}