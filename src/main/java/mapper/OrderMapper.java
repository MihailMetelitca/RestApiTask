package mapper;

import dto.OrderRequestDTO;
import dto.OrderResponseDTO;
import entity.Order;
import entity.User;
import org.mapstruct.*;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface OrderMapper {



    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderDate", ignore = true)
    @Mapping(target = "amount", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntity(OrderRequestDTO request, @MappingTarget Order order);

    OrderResponseDTO toResponseDTO(Order order);

    default Order createOrder (OrderRequestDTO requestDTO, User user){
        return Order.builder()
                .orderDate(LocalDateTime.now())
                .amount(requestDTO.amount())
                .status(String.valueOf(Order.OrderStatus.NEW))
                .user(user)
                .build();
    }
}
