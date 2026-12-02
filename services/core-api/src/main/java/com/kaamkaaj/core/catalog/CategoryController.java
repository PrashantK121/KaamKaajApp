package com.kaamkaaj.core.catalog;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/categories")
public class CategoryController {

    public record CategoryDto(String id, String nameEn, String nameHi, String iconKey) {}

    private final CategoryRepository repository;

    public CategoryController(CategoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CategoryDto> list() {
        return repository.findByActiveTrueOrderByNameEn().stream()
                .map(c -> new CategoryDto(c.getId(), c.getNameEn(), c.getNameHi(), c.getIconKey()))
                .toList();
    }

    // TODO(feature/category-requests): POST /v1/category-requests → CategoryRequest(PENDING) → admin queue
}
