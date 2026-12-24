package br.com.marketflow.catalog.controller;

import br.com.marketflow.catalog.dto.PageResponseDTO;
import br.com.marketflow.catalog.dto.ProductRequestDTO;
import br.com.marketflow.catalog.dto.ProductResponseDTO;
import br.com.marketflow.catalog.dto.ProductStatusRequestDTO;
import br.com.marketflow.catalog.security.AuthenticatedUser;
import br.com.marketflow.catalog.security.Role;
import br.com.marketflow.catalog.service.ProductService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Tag(name = "Products", description = "Product catalog with search, filters and pagination")
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO request) {
        return productService.create(request);
    }

    @GetMapping("/{id}")
    public ProductResponseDTO findById(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        return productService.findById(id, isAdmin(user));
    }

    @GetMapping
    public PageResponseDTO<ProductResponseDTO> search(@RequestParam(required = false) String name, @RequestParam(required = false) Long categoryId, @RequestParam(required = false) BigDecimal minPrice, @RequestParam(required = false) BigDecimal maxPrice, @ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable, @AuthenticationPrincipal AuthenticatedUser user) {
        return productService.search(name, categoryId, minPrice, maxPrice, isAdmin(user), pageable);
    }

    @PutMapping("/{id}")
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return productService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public ProductResponseDTO setActive(@PathVariable Long id, @Valid @RequestBody ProductStatusRequestDTO request) {
        return productService.setActive(id, request.active());
    }

    private boolean isAdmin(AuthenticatedUser user) {
        return user != null && user.role() == Role.ADMIN;
    }

}