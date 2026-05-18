package dto;


import entity.Order;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequestDTO(@NotNull(message = "Total is required")
                            @Positive(message = "Total must be positive")
                            double amount,

                              @NotNull(message = "Status is required")
                            Order.OrderStatus status) {


}
