package com.fintrack.api.controller;

import com.fintrack.api.dto.category.CategoryResponse;
import com.fintrack.domain.usecase.GetCategoriesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Categories")
@RequestMapping("/categories")
public class CategoryController {

    private final GetCategoriesUseCase getCategories;

    public CategoryController(GetCategoriesUseCase getCategories) {
        this.getCategories = getCategories;
    }

    @GetMapping
    @Operation(summary = "Lista las categorías, ordenadas por nombre")
    public List<CategoryResponse> list() {
        return getCategories.execute().stream().map(CategoryResponse::from).toList();
    }
}
