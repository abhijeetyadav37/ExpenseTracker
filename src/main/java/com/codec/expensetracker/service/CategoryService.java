package com.codec.expensetracker.service;

import com.codec.expensetracker.dto.CategoryRequest;
import com.codec.expensetracker.dto.CategoryResponse;
import com.codec.expensetracker.exception.ConflictException;
import com.codec.expensetracker.exception.NotFoundException;
import com.codec.expensetracker.model.Category;
import com.codec.expensetracker.repository.CategoryRepository;
import com.codec.expensetracker.repository.TransactionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<CategoryResponse> list() {
        return categoryRepository.findAll(Sort.by("name")).stream().map(CategoryService::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists");
        }
        return toResponse(categoryRepository.save(new Category(name)));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
        String name = request.name().trim();
        boolean renamed = !category.getName().equalsIgnoreCase(name);
        if (renamed && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists");
        }
        category.setName(name);
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
        if (transactionRepository.existsByCategoryId(id)) {
            throw new ConflictException("Category '" + category.getName()
                    + "' is used by transactions and cannot be deleted");
        }
        categoryRepository.delete(category);
    }

    private static CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName());
    }
}
