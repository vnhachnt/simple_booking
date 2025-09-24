package vtrip.vtrip.booking.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingDto {
    private Long id;
    private Long userId;
    private String status;
    private List<BookingItemDto> items;
}
