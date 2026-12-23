package com.fintrack.application.usecase;

import com.fintrack.domain.model.category.Category;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.usecase.GetCategoriesUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetCategoriesUseCaseImpl implements GetCategoriesUseCase {

    private final CategoryRepository categoryRepository;

    public GetCategoriesUseCaseImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> execute() {
        return categoryRepository.findAll();
    }
}
