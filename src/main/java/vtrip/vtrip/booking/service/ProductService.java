package vtrip.vtrip.booking.service;

import vtrip.vtrip.booking.dto.ProductRequest;
import vtrip.vtrip.booking.dto.ProductDto;
import vtrip.vtrip.booking.model.Product;
import org.springframework.data.domain.*;

public interface ProductService {
    ProductDto createProduct(ProductRequest req);
    ProductDto getProductById(Long id);
    Page<ProductDto> searchProduct(String name, String description, Pageable pageable);
    ProductDto toDto(Product product);
}
