package com.fintrack.domain.repository;

import com.fintrack.domain.model.category.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    /** Todas las categorías, ordenadas por nombre. */
    List<Category> findAll();

    Optional<Category> findById(Long id);
}
