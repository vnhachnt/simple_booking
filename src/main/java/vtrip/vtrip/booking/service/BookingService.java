package vtrip.vtrip.booking.service;

import vtrip.vtrip.booking.dto.BookingItemDto;
import vtrip.vtrip.booking.dto.BookingRequest;
import vtrip.vtrip.booking.dto.BookingDto;
import vtrip.vtrip.booking.model.Booking;
import vtrip.vtrip.booking.model.BookingItem;

public interface BookingService {
    BookingDto bookProduct(BookingRequest request);
    BookingDto getBookingDetails(Long bookingId);
    BookingItemDto toItemDto(BookingItem item);
    BookingDto toDto(Booking booking);
}