package com.boardbooker.service;

import com.boardbooker.dto.category.CategoryCreateRequest;
import com.boardbooker.dto.category.CategoryResponse;
import com.boardbooker.dto.category.CategoryUpdateRequest;
import com.boardbooker.exception.ConflictException;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.model.GameCategory;
import com.boardbooker.repository.GameCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final GameCategoryRepository gameCategoryRepository;

    public List<CategoryResponse> getAllCategories() {
        return gameCategoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse getCategoryById(UUID categoryId) {
        GameCategory category = gameCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Категория", categoryId));
        return mapToResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryCreateRequest request) {
        if (gameCategoryRepository.findByName(request.getName()).isPresent()) {
            throw new ConflictException("Категория с таким названием уже существует");
        }

        GameCategory category = GameCategory.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        category = gameCategoryRepository.save(category);
        return mapToResponse(category);
    }

    @Transactional
    public CategoryResponse updateCategory(UUID categoryId, CategoryUpdateRequest request) {
        GameCategory category = gameCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Категория", categoryId));

        if (request.getName() != null) {
            gameCategoryRepository.findByName(request.getName())
                    .ifPresent(existing -> {
                        if (!existing.getGameCategoryId().equals(categoryId)) {
                            throw new ConflictException("Категория с таким названием уже существует");
                        }
                    });
            category.setName(request.getName());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }

        category = gameCategoryRepository.save(category);
        return mapToResponse(category);
    }

    @Transactional
    public void deleteCategory(UUID categoryId) {
        GameCategory category = gameCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Категория", categoryId));

        if (!category.getLinks().isEmpty()) {
            throw new ConflictException("Невозможно удалить категорию, так как она используется в играх");
        }

        gameCategoryRepository.delete(category);
    }

    private CategoryResponse mapToResponse(GameCategory category) {
        return CategoryResponse.builder()
                .gameCategoryId(category.getGameCategoryId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}


