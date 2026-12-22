package br.com.marketflow.catalog.service;

import br.com.marketflow.catalog.dto.ProductRequestDTO;
import br.com.marketflow.catalog.dto.ProductResponseDTO;
import br.com.marketflow.catalog.entity.Product;
import br.com.marketflow.catalog.exception.ProductNotFoundException;
import br.com.marketflow.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id, boolean isAdmin) {
        var product = findProduct(id);

        if (!product.isActive() && !isAdmin)
            throw new ProductNotFoundException();

        return ProductResponseDTO.from(product);
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        var category = categoryService.findCategory(request.categoryId());

        var product = new Product(
                request.name().trim(),
                normalize(request.description()),
                request.price(),
                category);

        return ProductResponseDTO.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        var product = findProduct(id);

        var category = categoryService.findCategory(request.categoryId());

        product.update(request.name().trim(), normalize(request.description()), request.price(), category);

        return ProductResponseDTO.from(product);
    }

    @Transactional
    public ProductResponseDTO setActive(Long id, boolean active) {
        var product = findProduct(id);

        product.setActive(active);

        return ProductResponseDTO.from(product);
    }

    private Product findProduct(Long id) {
        return productRepository
                .findById(id)
                .orElseThrow(ProductNotFoundException::new);
    }

    private String normalize(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

}