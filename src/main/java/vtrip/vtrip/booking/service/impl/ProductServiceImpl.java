package vtrip.vtrip.booking.service.impl;

import vtrip.vtrip.booking.dto.ProductRequest;
import vtrip.vtrip.booking.dto.ProductDto;
import vtrip.vtrip.booking.model.Product;
import vtrip.vtrip.booking.repository.ProductRepository;
import vtrip.vtrip.booking.service.ProductService;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @CachePut(cacheNames = "productById", key = "#result.id")
    @CacheEvict(cacheNames = "productSearch", allEntries = true)
    public ProductDto createProduct(final ProductRequest request) {
        final Product product = new Product();
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        final Product saved = productRepository.save(product);
        return toDto(saved);
    }

    @Override
    @Cacheable(cacheNames = "productById", key = "#id")
    public ProductDto getProductById(final Long id) {
        final Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        return toDto(product);
    }

    @Override
    @Cacheable(
            cacheNames = "productSearch",
            key = "T(java.util.Objects).toString(#name)+'|'+T(java.util.Objects).toString(#description)+'|'+#pageable.pageNumber+'|'+#pageable.pageSize+'|'+T(java.util.Objects).toString(#pageable.sort)"
    )
    public Page<ProductDto> searchProduct(final String name,
                                          final String description,
                                          final Pageable pageable) {
        final Specification<Product> spec = (root, query, cb) -> {
            final List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isEmpty()) {
                predicates.add(
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase(Locale.ROOT) + "%")
                );
            }
            if (description != null && !description.isEmpty()) {
                predicates.add(
                        cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase(Locale.ROOT) + "%")
                );
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec, pageable).map(this::toDto);
    }

    @Override
    public ProductDto toDto(final Product p) {
        final ProductDto dto = new ProductDto();
        dto.setId(p.getId());
        dto.setSku(p.getSku());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setPrice(p.getPrice());
        dto.setStock(p.getStock());
        return dto;
    }
}
