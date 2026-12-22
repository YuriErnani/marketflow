package br.com.marketflow.catalog.service;

import br.com.marketflow.catalog.dto.PageResponseDTO;
import br.com.marketflow.catalog.dto.ProductRequestDTO;
import br.com.marketflow.catalog.dto.ProductResponseDTO;
import br.com.marketflow.catalog.entity.Product;
import br.com.marketflow.catalog.event.ProductCreatedEvent;
import br.com.marketflow.catalog.exception.InvalidSortException;
import br.com.marketflow.catalog.exception.ProductNotFoundException;
import br.com.marketflow.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "price", "createdAt");

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ApplicationEventPublisher eventPublisher;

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

        var product = productRepository.save(new Product(
                request.name().trim(),
                normalize(request.description()),
                request.price(),
                category));

        eventPublisher.publishEvent(new ProductCreatedEvent(product.getId(), product.getName(), product.getCreatedAt()));

        return ProductResponseDTO.from(product);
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

    @Transactional(readOnly = true)
    public PageResponseDTO<ProductResponseDTO> search(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, boolean isAdmin, Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!SORTABLE_FIELDS.contains(order.getProperty()))
                throw new InvalidSortException(order.getProperty());
        });

        var term = name == null ? "" : name.trim();

        var page = productRepository
                .search(term, categoryId, minPrice, maxPrice, isAdmin, pageable)
                .map(ProductResponseDTO::from);

        return PageResponseDTO.from(page);
    }

}