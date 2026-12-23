package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.category.Category;
import com.fintrack.domain.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaRepository;

    public CategoryRepositoryAdapter(JpaCategoryRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll(Sort.by("name"));
    }

    @Override
    public Optional<Category> findById(Long id) {
        return jpaRepository.findById(id);
    }
}
