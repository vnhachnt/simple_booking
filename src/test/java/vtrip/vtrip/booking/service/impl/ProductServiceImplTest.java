package vtrip.vtrip.booking.service.impl;

import vtrip.vtrip.booking.dto.ProductDto;
import vtrip.vtrip.booking.dto.ProductRequest;
import vtrip.vtrip.booking.model.Product;
import vtrip.vtrip.booking.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateProduct() {
        ProductRequest request = new ProductRequest();
        request.setSku("IP15");
        request.setName("iPhone 15");
        request.setDescription("Latest model");
        request.setPrice(new BigDecimal("1200.00"));
        request.setStock(5);

        Product saved = new Product();
        saved.setId(1L);
        saved.setSku("IP15");
        saved.setName("iPhone 15");
        saved.setDescription("Latest model");
        saved.setPrice(new BigDecimal("1200.00"));
        saved.setStock(5);

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        ProductDto dto = productService.createProduct(request);

        assertNotNull(dto);
        assertEquals("iPhone 15", dto.getName());
        assertEquals(new BigDecimal("1200.00"), dto.getPrice());
        assertEquals(5, dto.getStock());
        assertEquals("IP15", dto.getSku());

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testGetProductById_Found() {
        Product product = new Product();
        product.setId(1L);
        product.setSku("MBP");
        product.setName("MacBook Pro");
        product.setDescription("M3 Pro");
        product.setPrice(new BigDecimal("2500.00"));
        product.setStock(3);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDto dto = productService.getProductById(1L);

        assertNotNull(dto);
        assertEquals("MacBook Pro", dto.getName());
        assertEquals("MBP", dto.getSku());
    }

    @Test
    void testGetProductById_NotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.getProductById(999L));
    }

    @Test
    void testSearchProduct_ByNameAndDescription() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());

        Product p1 = new Product();
        p1.setId(1L);
        p1.setName("MacBook Pro");
        p1.setSku("MBP");
        p1.setDescription("Apple laptop");
        p1.setPrice(new BigDecimal("2500.00"));
        p1.setStock(2);

        Page<Product> page = new PageImpl<>(List.of(p1), pageable, 1);

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<ProductDto> result = productService.searchProduct("mac", "laptop", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("MBP", result.getContent().get(0).getSku());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }
}
