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

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
}
