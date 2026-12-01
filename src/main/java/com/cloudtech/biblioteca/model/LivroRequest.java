package com.cloudtech.biblioteca.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LivroRequest(
		@NotBlank(message = "O título é obrigatório") String titulo,
		@NotBlank(message = "O autor é obrigatório") String autor,
		@NotBlank(message = "A editora é obrigatória") String editora,
		@NotNull(message = "O ano é obrigatório")
		@Min(value = 0, message = "O ano deve ser maior ou igual a 0")
		@Max(value = 9999, message = "O ano deve ser menor ou igual a 9999") Integer ano,
		@NotBlank(message = "A categoria é obrigatória") String categoria,
		@NotNull(message = "O status é obrigatório")
		@Pattern(regexp = "Disponível|Emprestado", message = "O status deve ser Disponível ou Emprestado") String status) {
	public Livro paraLivro(long id) {
		return new Livro(id, titulo, autor, editora, ano, categoria, status);
	}
}
