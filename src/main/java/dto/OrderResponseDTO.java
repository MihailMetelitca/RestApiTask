package dto;

import com.fasterxml.jackson.annotation.JsonView;
import entity.Order;
import view.Views;

import java.time.LocalDateTime;

public record OrderResponseDTO(
        @JsonView(Views.UserSummary.class)
        Long id,

        @JsonView(Views.UserSummary.class)
        LocalDateTime orderDate,

        @JsonView(Views.UserSummary.class)
        double amount,

        @JsonView(Views.UserSummary.class)
        Order.OrderStatus status
) {}
