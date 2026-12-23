package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCategoryRepository extends JpaRepository<Category, Long> {
}
