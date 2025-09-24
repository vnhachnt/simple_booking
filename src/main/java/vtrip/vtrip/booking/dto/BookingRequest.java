package vtrip.vtrip.booking.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    private Long userId;
    private List<BookingItemRequest> items;
}
