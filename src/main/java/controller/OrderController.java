package controller;

import com.fasterxml.jackson.annotation.JsonView;
import dto.OrderRequestDTO;
import dto.OrderResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.OrderService;
import view.Views;

@RestController
@RequestMapping("./api/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @JsonView(Views.UserSummary.class)
    public ResponseEntity<Page<OrderResponseDTO>> getOrdersByUser(@PathVariable Long userId,
                                                                  @PageableDefault(size = 10, sort = "orderDate",
                                                               direction = Sort.Direction.DESC) Pageable pageble) {
        Page<OrderResponseDTO> orders = orderService.getOrdersByUserId(userId, pageble);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    @JsonView(Views.UserDetails.class)
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId){
        OrderResponseDTO order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    @PostMapping
    @JsonView(Views.UserSummary.class)
    public ResponseEntity<OrderResponseDTO> createOrder(@PathVariable Long userId, @Valid @RequestBody OrderRequestDTO request) {
        OrderResponseDTO createdOrder = orderService.createOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @PutMapping("/{orderId}")
    @JsonView(Views.UserSummary.class)
    public ResponseEntity<OrderResponseDTO> updateOrder (@PathVariable Long orderId,@Valid @RequestBody OrderRequestDTO request ){
        OrderResponseDTO updatedOrder = orderService.updateOrder(orderId,request);
        return ResponseEntity.ok(updatedOrder);
    }



    // DELETE /api/users/{userId}/orders/{orderId}
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.noContent().build();
    }




}
