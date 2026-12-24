package br.com.marketflow.catalog.service;

import br.com.marketflow.catalog.dto.CategoryRequestDTO;
import br.com.marketflow.catalog.dto.CategoryResponseDTO;
import br.com.marketflow.catalog.entity.Category;
import br.com.marketflow.catalog.exception.CategoryAlreadyExistsException;
import br.com.marketflow.catalog.exception.CategoryNotFoundException;
import br.com.marketflow.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO request) {
        var name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name))
            throw new CategoryAlreadyExistsException();

        var category = new Category(name, normalize(request.description()));

        return CategoryResponseDTO.from(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO findById(Long id) {
        return CategoryResponseDTO.from(findCategory(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAll() {
        return categoryRepository
                .findAll(Sort.by("name"))
                .stream()
                .map(CategoryResponseDTO::from)
                .toList();
    }

    @Transactional
    public CategoryResponseDTO update(Long id, CategoryRequestDTO request) {
        var category = findCategory(id);

        var name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id))
            throw new CategoryAlreadyExistsException();

        category.update(name, normalize(request.description()));

        return CategoryResponseDTO.from(category);
    }

    private String normalize(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

    public Category findCategory(Long id) {
        return categoryRepository
                .findById(id)
                .orElseThrow(CategoryNotFoundException::new);
    }

}