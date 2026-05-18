package controller;


import dto.OrderRequestDTO;
import dto.OrderResponseDTO;
import entity.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mihailmetelitca.restapitask.RestApiTaskApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import service.OrderService;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(classes = RestApiTaskApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("OrderController Tests")
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private OrderResponseDTO order1;

    @BeforeEach
    void setUp() {
        order1 = new OrderResponseDTO(
                1L,
                LocalDateTime.now(),
                20.0,
                Order.OrderStatus.PAID
        );
    }

    @Test
    @DisplayName("Should create order")
    void createOrder_usingMediaTypeApplicationJson() throws Exception {
        // Given
        OrderRequestDTO request = new OrderRequestDTO(20.0, Order.OrderStatus.NEW);

        OrderResponseDTO createdOrder = new OrderResponseDTO(
                10L,
                LocalDateTime.now(),
                20.0,
                Order.OrderStatus.NEW
        );

        when(orderService.createOrder(eq(1L), any(OrderRequestDTO.class))).thenReturn(createdOrder);

        // When & Then
        mockMvc.perform(post("/api/users/{userId}/orders", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.amount").value(20.0));
    }

    @Test
    @DisplayName("Should get orders - using APPLICATION_JSON_VALUE")
    void getOrders_usingApplicationJsonValue() throws Exception {
        // Given
        Page<OrderResponseDTO> orderPage = new PageImpl<>(Arrays.asList(order1));
        when(orderService.getOrdersByUserId(eq(1L), any(Pageable.class))).thenReturn(orderPage);

        // When & Then
        mockMvc.perform(get("/api/users/{userId}/orders", 1L)
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    @DisplayName("Should update order - using string literal")
    void updateOrder_usingStringLiteral() throws Exception {
        // Given
        OrderRequestDTO request = new  OrderRequestDTO(20.0,Order.OrderStatus.PAID);

        OrderResponseDTO updatedOrder = new OrderResponseDTO(
                1L,
                LocalDateTime.now(),
                20.0,
                Order.OrderStatus.DELIVERED
        );

        when(orderService.updateOrder(eq(1L), any(OrderRequestDTO.class))).thenReturn(updatedOrder);

        // When & Then
        mockMvc.perform(put("/api/users/{userId}/orders/{orderId}", 1L, 1L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }
}
