package com.fintrack.domain.usecase;

import com.fintrack.domain.model.category.Category;

import java.util.List;

public interface GetCategoriesUseCase {

    List<Category> execute();
}
