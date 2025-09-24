package vtrip.vtrip.booking.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BookingItemDto {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
}