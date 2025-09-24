package vtrip.vtrip.booking.dto;

import lombok.Data;

@Data
public class BookingItemRequest {
    private Long productId;
    private int quantity;
}