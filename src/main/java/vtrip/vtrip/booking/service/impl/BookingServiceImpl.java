package vtrip.vtrip.booking.service.impl;

import vtrip.vtrip.booking.dto.BookingItemDto;
import vtrip.vtrip.booking.dto.BookingRequest;
import vtrip.vtrip.booking.dto.BookingDto;
import vtrip.vtrip.booking.model.Booking;
import vtrip.vtrip.booking.model.BookingItem;
import vtrip.vtrip.booking.model.Product;
import vtrip.vtrip.booking.repository.BookingItemRepository;
import vtrip.vtrip.booking.repository.BookingRepository;
import vtrip.vtrip.booking.repository.ProductRepository;
import vtrip.vtrip.booking.service.BookingService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final ProductRepository productRepository;

    public BookingServiceImpl(final BookingRepository bookingRepository,
                              final BookingItemRepository bookingItemRepository,
                              final ProductRepository productRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
        this.productRepository = productRepository;
    }

    @Override
    public BookingDto bookProduct(final BookingRequest request) {
        final Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);

        final List<BookingItem> items = request.getItems().stream()
                .map(reqItem -> {
                    final Product product = productRepository.findById(reqItem.getProductId())
                            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
                    if (product.getStock() < reqItem.getQuantity()) {
                        throw new IllegalArgumentException("Not enough stock for product: " + product.getName());
                    }

                    product.setStock(product.getStock() - reqItem.getQuantity());
                    productRepository.save(product);

                    final BookingItem item = new BookingItem();
                    item.setBooking(booking);
                    item.setProduct(product);
                    item.setQuantity(reqItem.getQuantity());
                    item.setUnitPrice(product.getPrice());
                    bookingItemRepository.save(item);
                    return item;
                })
                .collect(Collectors.toList());

        booking.setItems(items);
        return toDto(booking);
    }


    @Override
    public BookingDto getBookingDetails(final Long bookingId) {
        final Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        return toDto(booking);
    }

    @Override
    public BookingItemDto toItemDto(final BookingItem item) {
        final BookingItemDto dto = new BookingItemDto();
        dto.setProductId(item.getProduct().getId());
        dto.setProductName(item.getProduct().getName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        return dto;
    }

    @Override
    public BookingDto toDto(final Booking booking) {
        final BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUserId());
        dto.setStatus(booking.getStatus());
        final List<BookingItemDto> itemDtos = booking.getItems().stream()
                .map(this::toItemDto)
                .collect(Collectors.toList());
        dto.setItems(itemDtos);
        return dto;
    }
}