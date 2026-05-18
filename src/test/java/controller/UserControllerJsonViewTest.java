package controller;

import dto.OrderResponseDTO;
import dto.UserRequestDTO;
import dto.UserResponseDTO;
import entity.Order;
import org.junit.jupiter.api.*;
import org.mihailmetelitca.restapitask.RestApiTaskApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import service.UserService;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = RestApiTaskApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("UserController Tests with @JsonView")
public class UserControllerJsonViewTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private UserService userService;

    private UserResponseDTO userWithOrders;
    private UserResponseDTO  userWithoutOrders;
    private OrderResponseDTO order1;
    private OrderResponseDTO order2;


    @BeforeEach
    void setUp(){
        order1 =new OrderResponseDTO(
                1L,
                LocalDateTime.now(),
                10.0,
                Order.OrderStatus.NEW
        );
        order2 = new OrderResponseDTO(
                2L,
                LocalDateTime.now(),
                10.0,
                Order.OrderStatus.PAID
        );

        userWithOrders = new UserResponseDTO(
                1L,
                "John Doe",
                "john@example.com",
                Arrays.asList(order1, order2)
        );

        userWithoutOrders = new UserResponseDTO(
                2L,
                "Jane Smith",
                "jane@example.com",
                null
        );
    }

    @Nested
    @DisplayName("GET /api/users - Summary View Tests")
    class GetAllUsersTests {

        @Test
        @DisplayName("Should return users without orders (Summary view)")
        void getAllUsers_shouldReturnUsersWithoutOrders() throws Exception {
            // Given
            Page<UserResponseDTO> userPage = new PageImpl<>(
                    Arrays.asList(userWithoutOrders,
                            new UserResponseDTO(3L, "Bob Johnson", "bob@example.com", null))
            );
            when(userService.getAllUsers(any(Pageable.class))).thenReturn(userPage);

            // When & Then
            MvcResult result = mockMvc.perform(get("/api/users")
                            .param("page", "0")
                            .param("size", "10")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].id").value(2))
                    .andExpect(jsonPath("$.content[0].name").value("Jane Smith"))
                    .andExpect(jsonPath("$.content[0].email").value("jane@example.com"))
                    .andExpect(jsonPath("$.content[0].orders").doesNotExist())
                    .andExpect(jsonPath("$.content[1].orders").doesNotExist())
                    .andReturn();

            // Verify orders field is not present in JSON
            String responseJson = result.getResponse().getContentAsString();
            assertThat(responseJson).doesNotContain("orders");
            assertThat(responseJson).contains("id", "name", "email");
        }

        @Test
        @DisplayName("Should handle pagination correctly")
        void getAllUsers_shouldHandlePagination() throws Exception {
            // Given
            Pageable pageable = PageRequest.of(0, 5);
            Page<UserResponseDTO> userPage = new PageImpl<>(
                    Arrays.asList(userWithoutOrders),
                    pageable,
                    1
            );
            when(userService.getAllUsers(any(Pageable.class))).thenReturn(userPage);

            // When & Then
            mockMvc.perform(get("/api/users")
                            .param("page", "0")
                            .param("size", "5")
                            .param("sort", "id,desc")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                    .andExpect(jsonPath("$.pageable.pageSize").value(5))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.totalPages").value(1));
        }

        @Test
        @DisplayName("Should return empty page when no users exist")
        void getAllUsers_shouldReturnEmptyPage() throws Exception {
            // Given
            Page<UserResponseDTO> emptyPage = Page.empty();
            when(userService.getAllUsers(any(Pageable.class))).thenReturn(emptyPage);

            // When & Then
            mockMvc.perform(get("/api/users")
                            .param("page", "0")
                            .param("size", "10")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0))
                    .andExpect(jsonPath("$.totalElements").value(0));
        }
    }

    @Nested
    @DisplayName("GET /api/users/{id} - Details View Tests")
    class GetUserByIdTests {

        @Test
        @DisplayName("Should return user with orders (Details view)")
        void getUserById_shouldReturnUserWithOrders() throws Exception {
            // Given
            when(userService.getUserById(1L)).thenReturn(userWithOrders);

            // When & Then
            MvcResult result = mockMvc.perform(get("/api/users/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("John Doe"))
                    .andExpect(jsonPath("$.email").value("john@example.com"))
                    .andExpect(jsonPath("$.orders").isArray())
                    .andExpect(jsonPath("$.orders.length()").value(2))
                    .andExpect(jsonPath("$.orders[0].id").value(1))
                    .andExpect(jsonPath("$.orders[0].total").value(100.00))
                    .andExpect(jsonPath("$.orders[0].status").value("PAID"))
                    .andExpect(jsonPath("$.orders[1].id").value(2))
                    .andExpect(jsonPath("$.orders[1].total").value(50.00))
                    .andReturn();

            // Verify orders field is present in JSON
            String responseJson = result.getResponse().getContentAsString();
            assertThat(responseJson).contains("orders");
            assertThat(responseJson).contains("orderDate", "total", "status");
        }

        @Test
        @DisplayName("Should return user without orders when orders list is empty")
        void getUserById_shouldReturnUserWithEmptyOrders() throws Exception {
            // Given
            when(userService.getUserById(2L)).thenReturn(userWithoutOrders);

            // When & Then
            mockMvc.perform(get("/api/users/{id}", 2L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(2))
                    .andExpect(jsonPath("$.name").value("Jane Smith"))
                    .andExpect(jsonPath("$.orders").doesNotExist());
        }

        @Test
        @DisplayName("Should return 404 when user not found")
        void getUserById_shouldReturn404WhenUserNotFound() throws Exception {
            // Given
            when(userService.getUserById(999L))
                    .thenThrow(new RuntimeException("User not found with id: 999"));

            // When & Then
            mockMvc.perform(get("/api/users/{id}", 999L)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/users - Create User Tests")
    class CreateUserTests {

        @Test
        @DisplayName("Should create user and return Summary view")
        void createUser_shouldReturnCreatedUser() throws Exception {
            // Given
            UserRequestDTO request = new UserRequestDTO(
                    "New User",
                    "newuser@example.com"
            );

            UserResponseDTO createdUser = new UserResponseDTO(
                    10L,
                    "New User",
                    "newuser@example.com",
                    null
            );

            when(userService.createUser(any(UserRequestDTO.class))).thenReturn(createdUser);

            // When & Then
            MvcResult result = mockMvc.perform(post("/api/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.name").value("New User"))
                    .andExpect(jsonPath("$.email").value("newuser@example.com"))
                    .andExpect(jsonPath("$.orders").doesNotExist())
                    .andReturn();

            String responseJson = result.getResponse().getContentAsString();
            assertThat(responseJson).doesNotContain("orders");
        }

        @Test
        @DisplayName("Should return validation error for invalid email")
        void createUser_shouldReturnValidationErrorForInvalidEmail() throws Exception {
            // Given
            UserRequestDTO request = new UserRequestDTO(
                    "Invalid User",
                    "invalid-email"
            );

            // When & Then
            mockMvc.perform(post("/api/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Validation Error"));
        }

        @Test
        @DisplayName("Should return validation error for blank name")
        void createUser_shouldReturnValidationErrorForBlankName() throws Exception {
            // Given
            UserRequestDTO request = new UserRequestDTO(
                    "",
                    "test@example.com"
            );

            // When & Then
            mockMvc.perform(post("/api/users")
                            .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /api/users/{id} - Update User Tests")
    class UpdateUserTests {

        @Test
        @DisplayName("Should update user and return Summary view")
        void updateUser_shouldReturnUpdatedUser() throws Exception {
            // Given
            UserRequestDTO request = new UserRequestDTO(
                    "Updated Name",
                    "updated@example.com"
            );

            UserResponseDTO updatedUser = new UserResponseDTO(
                    1L,
                    "Updated Name",
                    "updated@example.com",
                    null
            );

            when(userService.updateUser(eq(1L), any(UserRequestDTO.class))).thenReturn(updatedUser);

            // When & Then
            MvcResult result = mockMvc.perform(put("/api/users/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Updated Name"))
                    .andExpect(jsonPath("$.email").value("updated@example.com"))
                    .andExpect(jsonPath("$.orders").doesNotExist())
                    .andReturn();

            String responseJson = result.getResponse().getContentAsString();
            assertThat(responseJson).doesNotContain("orders");
        }
    }

}
