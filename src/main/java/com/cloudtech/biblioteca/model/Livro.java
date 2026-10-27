package com.cloudtech.biblioteca.model;

public record Livro(
		long id,
		String titulo,
		String autor,
		String editora,
		int ano,
		String categoria,
		String status) {
}