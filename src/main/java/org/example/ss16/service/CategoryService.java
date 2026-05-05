package org.example.ss16.service;

import lombok.RequiredArgsConstructor;
import org.example.ss16.model.Category;
import org.example.ss16.repository.CategoryRepository;
import org.example.ss16.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public boolean deleteById(Long id) {
        if (productRepository.existsByCategoryId(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
