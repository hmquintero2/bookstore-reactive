package com.bookstorereactive.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("libros")
public record Libro(
        @Id Long id,
        String titulo,
        String autor,
        Double precio,
        String categoria
) {}
