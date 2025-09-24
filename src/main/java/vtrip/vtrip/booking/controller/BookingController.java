package vtrip.vtrip.booking.controller;

import vtrip.vtrip.booking.dto.BookingRequest;
import vtrip.vtrip.booking.dto.BookingDto;
import vtrip.vtrip.booking.dto.ProductDto;
import vtrip.vtrip.booking.dto.ProductRequest;
import vtrip.vtrip.booking.service.BookingService;
import vtrip.vtrip.booking.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final ProductService productService;
    private final BookingService bookingService;

    public BookingController(final ProductService productService,final BookingService bookingService) {
        this.productService = productService;
        this.bookingService = bookingService;
    }

    @PostMapping("/products")
    public ProductDto addProduct(final @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @GetMapping("/products/search")
    public List<ProductDto> searchProduct(final @RequestParam(required = false) String name,
                                          final @RequestParam(required = false) String description,
                                          final Pageable pageable) {
        return productService.searchProduct(name, description, pageable).getContent();
    }

    @PostMapping("/booking")
    public BookingDto bookProduct(final @RequestBody BookingRequest request) {
        return bookingService.bookProduct(request);
    }

    @GetMapping("/booking/{id}")
    public BookingDto getBooking(final @PathVariable Long id) {
        return bookingService.getBookingDetails(id);
    }
}
