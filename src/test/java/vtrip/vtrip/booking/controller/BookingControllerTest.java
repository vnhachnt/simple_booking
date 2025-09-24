package vtrip.vtrip.booking.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vtrip.vtrip.booking.dto.*;
import vtrip.vtrip.booking.service.BookingService;
import vtrip.vtrip.booking.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private BookingService bookingService;

    @Test
    void addProduct_shouldReturnCreatedProduct() throws Exception {
        ProductRequest req = new ProductRequest();
        req.setSku("SKU1"); req.setName("Phone"); req.setDescription("desc"); req.setPrice(new BigDecimal("10")); req.setStock(2);
        ProductDto dto = new ProductDto();
        dto.setId(1L); dto.setSku("SKU1"); dto.setName("Phone"); dto.setDescription("desc"); dto.setPrice(new BigDecimal("10")); dto.setStock(2);

        when(productService.createProduct(any(ProductRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SKU1\",\"name\":\"Phone\",\"description\":\"desc\",\"price\":10,\"stock\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU1"));
    }

    @Test
    void searchProduct_shouldReturnList() throws Exception {
        ProductDto p = new ProductDto(); p.setId(1L); p.setSku("SKU1"); p.setName("Phone"); p.setDescription("d"); p.setPrice(new BigDecimal("10")); p.setStock(2);
        when(productService.searchProduct(anyString(), anyString(), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(p), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/products/search").param("name","ph").param("description","d"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU1"));
    }

    @Test
    void bookProduct_shouldReturnBooking() throws Exception {
        BookingDto dto = new BookingDto(); dto.setId(9L); dto.setUserId(100L); dto.setStatus("CONFIRMED"); dto.setItems(List.of());
        when(bookingService.bookProduct(any(BookingRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":100,\"items\":[{\"productId\":1,\"quantity\":2}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.userId").value(100));
    }

    @Test
    void getBooking_shouldReturnDetail() throws Exception {
        BookingDto dto = new BookingDto(); dto.setId(9L); dto.setUserId(100L); dto.setStatus("CONFIRMED"); dto.setItems(List.of());
        when(bookingService.getBookingDetails(9L)).thenReturn(dto);

        mockMvc.perform(get("/api/booking/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
