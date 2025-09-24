package vtrip.vtrip.booking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import vtrip.vtrip.booking.dto.BookingDto;
import vtrip.vtrip.booking.dto.BookingItemRequest;
import vtrip.vtrip.booking.dto.BookingRequest;
import vtrip.vtrip.booking.model.Booking;
import vtrip.vtrip.booking.model.BookingItem;
import vtrip.vtrip.booking.model.Product;
import vtrip.vtrip.booking.repository.BookingItemRepository;
import vtrip.vtrip.booking.repository.BookingRepository;
import vtrip.vtrip.booking.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingItemRepository bookingItemRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testBookProduct_Success() {
        BookingRequest request = new BookingRequest();
        request.setUserId(100L);
        BookingItemRequest bir = new BookingItemRequest();
        bir.setProductId(1L);
        bir.setQuantity(2);
        request.setItems(List.of(bir));

        Product product = new Product();
        product.setId(1L);
        product.setName("MacBook Pro");
        product.setStock(5);
        product.setPrice(new BigDecimal("2500.00"));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });
        when(bookingItemRepository.save(any(BookingItem.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingDto dto = bookingService.bookProduct(request);

        assertNotNull(dto);
        assertEquals(100L, dto.getUserId());
        assertEquals("CONFIRMED", dto.getStatus());
        assertEquals(1, dto.getItems().size());
        verify(productRepository, times(1)).save(any(Product.class));

        // stock reduced
        assertEquals(3, product.getStock());

        // booking saved with items
        ArgumentCaptor<BookingItem> itemCaptor = ArgumentCaptor.forClass(BookingItem.class);
        verify(bookingItemRepository, times(1)).save(itemCaptor.capture());
        assertEquals(2, itemCaptor.getValue().getQuantity());
    }

    @Test
    void testBookProduct_NotEnoughStock() {
        BookingRequest request = new BookingRequest();
        request.setUserId(100L);
        BookingItemRequest bir = new BookingItemRequest();
        bir.setProductId(1L);
        bir.setQuantity(10);
        request.setItems(List.of(bir));

        Product product = new Product();
        product.setId(1L);
        product.setName("MacBook Pro");
        product.setStock(5);
        product.setPrice(new BigDecimal("2500.00"));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });

        assertThrows(IllegalArgumentException.class, () -> bookingService.bookProduct(request));
        verify(bookingItemRepository, never()).save(any());
        // stock unchanged
        assertEquals(5, product.getStock());
    }

    @Test
    void testGetBookingDetails_Found() {
        Booking b = new Booking();
        b.setId(10L);
        b.setUserId(100L);
        b.setStatus("CONFIRMED");
        b.setItems(List.of());
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(b));

        BookingDto dto = bookingService.getBookingDetails(10L);
        assertEquals(10L, dto.getId());
        assertEquals(100L, dto.getUserId());
        assertEquals("CONFIRMED", dto.getStatus());
    }
}
