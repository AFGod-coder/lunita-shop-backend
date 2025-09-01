package com.lunita.shop.lunita_ecommerce.Service;
import com.lunita.shop.lunita_ecommerce.dto.Order.OrderItemRequest;
import com.lunita.shop.lunita_ecommerce.dto.Order.OrderRequest;
import com.lunita.shop.lunita_ecommerce.model.Order;
import com.lunita.shop.lunita_ecommerce.model.OrderItem;
import com.lunita.shop.lunita_ecommerce.model.Product;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.OrderRepository;
import com.lunita.shop.lunita_ecommerce.repository.ProductRepository;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import com.lunita.shop.lunita_ecommerce.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_WithValidData_ShouldCreateOrder() {
        
        String userEmail = "test@example.com";
        User user = new User();
        user.setId(1L);
        user.setEmail(userEmail);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(10);

        OrderItemRequest itemRequest = new OrderItemRequest(1L, 2);
        OrderRequest orderRequest = new OrderRequest(List.of(itemRequest));

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        
        Order result = orderService.createOrder(orderRequest, userEmail);

        
        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals(Order.Status.CREATED, result.getStatus());
        assertEquals(1, result.getItems().size());
        assertEquals(new BigDecimal("59.98"), result.getTotal());

        verify(userRepository, times(1)).findByEmail(userEmail);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_WithNonExistentUser_ShouldThrowException() {
        
        String userEmail = "nonexistent@example.com";
        OrderRequest orderRequest = new OrderRequest(List.of());

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.empty());

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(orderRequest, userEmail));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository, times(1)).findByEmail(userEmail);
        verifyNoInteractions(productRepository, orderRepository);
    }

    @Test
    void createOrder_WithNonExistentProduct_ShouldThrowException() {
        
        String userEmail = "test@example.com";
        User user = new User();
        user.setId(1L);

        OrderItemRequest itemRequest = new OrderItemRequest(999L, 1);
        OrderRequest orderRequest = new OrderRequest(List.of(itemRequest));

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(orderRequest, userEmail));

        assertEquals("Producto no encontrado: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_WithInsufficientStock_ShouldThrowException() {
        
        String userEmail = "test@example.com";
        User user = new User();
        user.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setStock(5); // Solo 5 disponibles

        OrderItemRequest itemRequest = new OrderItemRequest(1L, 10); // Pide 10
        OrderRequest orderRequest = new OrderRequest(List.of(itemRequest));

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(orderRequest, userEmail));

        assertEquals("Stock insuficiente para: Test Product", exception.getMessage());
        verify(productRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getUserOrders_ShouldReturnUserOrders() {
        
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Order order = new Order();
        order.setId(1L);

        Page<Order> expectedPage = new PageImpl<>(List.of(order));
        when(orderRepository.findByUserId(userId, pageable)).thenReturn(expectedPage);

        
        Page<Order> result = orderService.getUserOrders(userId, pageable);

        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
        verify(orderRepository, times(1)).findByUserId(userId, pageable);
    }

    @Test
    void getAllOrders_WithAllFilters_ShouldReturnFilteredOrders() {
        
        Pageable pageable = PageRequest.of(0, 10);
        Order.Status status = Order.Status.CREATED;
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);

        Order order = new Order();
        Page<Order> expectedPage = new PageImpl<>(List.of(order));

        when(orderRepository.findByStatusAndCreatedAtBetween(
                eq(status), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable))
        ).thenReturn(expectedPage);

        
        Page<Order> result = orderService.getAllOrders(pageable, status, startDate, endDate);

        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderRepository, times(1)).findByStatusAndCreatedAtBetween(
                eq(status), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable));
    }

    @Test
    void getAllOrders_WithStatusOnly_ShouldReturnStatusFilteredOrders() {
        
        Pageable pageable = PageRequest.of(0, 10);
        Order.Status status = Order.Status.PAID;

        Order order = new Order();
        Page<Order> expectedPage = new PageImpl<>(List.of(order));

        when(orderRepository.findByStatus(status, pageable)).thenReturn(expectedPage);

        
        Page<Order> result = orderService.getAllOrders(pageable, status, null, null);

        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(orderRepository, times(1)).findByStatus(status, pageable);
    }

    @Test
    void updateOrderStatus_FromCreatedToPaid_ShouldUpdateStatus() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.Status.CREATED);

        // Crear items con productos
        Product product = new Product();
        product.setId(1L);
        product.setStock(5);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        order.setItems(List.of(item));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        
        Order result = orderService.updateOrderStatus(orderId, Order.Status.PAID);

        
        assertNotNull(result);
        assertEquals(Order.Status.PAID, result.getStatus());
        verify(orderRepository, times(1)).findById(orderId);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_FromCreatedToCancelled_ShouldUpdateStatusAndRestoreStock() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.Status.CREATED);

        Product product = new Product();
        product.setId(1L);
        product.setStock(5); // Stock inicial 5, se reservaron 2

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        order.setItems(List.of(item));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        
        Order result = orderService.updateOrderStatus(orderId, Order.Status.CANCELLED);

        
        assertNotNull(result);
        assertEquals(Order.Status.CANCELLED, result.getStatus());
        assertEquals(7, product.getStock()); // Stock debería ser 5 + 2 = 7
        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_FromPaidToCancelled_ShouldUpdateStatusAndRestoreStock() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.Status.PAID);

        Product product = new Product();
        product.setId(1L);
        product.setStock(3); // Stock después del pago

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        order.setItems(List.of(item));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        
        Order result = orderService.updateOrderStatus(orderId, Order.Status.CANCELLED);

        
        assertNotNull(result);
        assertEquals(Order.Status.CANCELLED, result.getStatus());
        assertEquals(5, product.getStock()); // Stock debería ser 3 + 2 = 5
        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void updateOrderStatus_FromCancelled_ShouldThrowException() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.Status.CANCELLED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.updateOrderStatus(orderId, Order.Status.PAID));

        assertEquals("No se puede modificar un pedido CANCELLED", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrderStatus_FromDelivered_ShouldThrowException() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(Order.Status.DELIVERED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.updateOrderStatus(orderId, Order.Status.PAID));

        assertEquals("No se puede modificar un pedido DELIVERED", exception.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrderById_ShouldReturnOrder() {
        
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        
        Optional<Order> result = orderService.getOrderById(orderId);

        
        assertTrue(result.isPresent());
        assertEquals(orderId, result.get().getId());
        verify(orderRepository, times(1)).findById(orderId);
    }

    @Test
    void getUserOrderById_ShouldReturnUserOrder() {
        
        Long orderId = 1L;
        Long userId = 1L;
        Order order = new Order();
        order.setId(orderId);

        when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

        
        Optional<Order> result = orderService.getUserOrderById(orderId, userId);

        
        assertTrue(result.isPresent());
        assertEquals(orderId, result.get().getId());
        verify(orderRepository, times(1)).findByIdAndUserId(orderId, userId);
    }

    @Test
    void countOrdersByStatus_ShouldReturnCount() {
        
        Order.Status status = Order.Status.CREATED;
        when(orderRepository.countByStatus(status)).thenReturn(5L);

        
        long result = orderService.countOrdersByStatus(status);

        
        assertEquals(5L, result);
        verify(orderRepository, times(1)).countByStatus(status);
    }

    @Test
    void getTotalRevenue_ShouldReturnRevenue() {
        
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 1, 31);
        BigDecimal expectedRevenue = new BigDecimal("1000.00");

        when(orderRepository.getTotalRevenueBetweenDates(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(expectedRevenue);

        
        BigDecimal result = orderService.getTotalRevenue(startDate, endDate);

        
        assertEquals(expectedRevenue, result);
        verify(orderRepository, times(1)).getTotalRevenueBetweenDates(
                any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void createOrder_WithMultipleItems_ShouldCalculateTotalCorrectly() {
        
        String userEmail = "test@example.com";
        User user = new User();
        user.setId(1L);

        Product product1 = new Product();
        product1.setId(1L);
        product1.setPrice(new BigDecimal("10.00"));
        product1.setStock(10);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setPrice(new BigDecimal("20.00"));
        product2.setStock(5);

        OrderItemRequest item1 = new OrderItemRequest(1L, 2); // 2 * 10.00 = 20.00
        OrderItemRequest item2 = new OrderItemRequest(2L, 1); // 1 * 20.00 = 20.00
        OrderRequest orderRequest = new OrderRequest(List.of(item1, item2));

        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        
        Order result = orderService.createOrder(orderRequest, userEmail);

        
        assertNotNull(result);
        assertEquals(new BigDecimal("40.00"), result.getTotal());
        assertEquals(2, result.getItems().size());
    }
}
