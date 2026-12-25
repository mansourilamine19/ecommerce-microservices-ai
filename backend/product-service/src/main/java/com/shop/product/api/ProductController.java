package com.shop.product.api;

import java.util.List;

import com.shop.product.domain.Product;
import com.shop.product.domain.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<ProductDto> list(@RequestParam(required = false) String q,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "20") int size) {
        return repo.search(blankToNull(q), blankToNull(category), PageRequest.of(page, size))
                .stream().map(ProductDto::of).toList();
    }

    @GetMapping("/{sku}")
    public ProductDto bySku(@PathVariable String sku) {
        return repo.findBySku(sku).map(ProductDto::of)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // TODO sécurité : réserver aux ADMIN (rôle porté par le JWT, relayé par le gateway)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductDto dto) {
        var p = new Product(dto.sku(), dto.name(), dto.description(), dto.price(), dto.category());
        return ProductDto.of(repo.save(p));
    }

    @PutMapping("/{sku}")
    @Transactional
    public ProductDto update(@PathVariable String sku, @Valid @RequestBody ProductDto dto) {
        var p = repo.findBySku(sku).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        p.update(dto.name(), dto.description(), dto.price(), dto.category(), dto.imageUrl());
        return ProductDto.of(p);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
