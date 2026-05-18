package dto;

import com.fasterxml.jackson.annotation.JsonView;
import view.Views;

import java.util.List;

public record UserResponseDTO(
        @JsonView(Views.UserSummary.class)
                              Long id,

        @JsonView(Views.UserSummary.class)
                String name,

        @JsonView(Views.UserSummary.class)
                String email,

        @JsonView(Views.UserDetails.class)
                List<OrderResponseDTO>orders
)
{

}
