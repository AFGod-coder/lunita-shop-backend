package com.lunita.shop.lunita_ecommerce.service;

import com.lunita.shop.lunita_ecommerce.dto.Order.OrderItemRequest;
import com.lunita.shop.lunita_ecommerce.dto.Order.OrderRequest;
import com.lunita.shop.lunita_ecommerce.exceptions.InsufficientStockException;
import com.lunita.shop.lunita_ecommerce.exceptions.InvalidStatusTransitionException;
import com.lunita.shop.lunita_ecommerce.exceptions.ResourceNotFoundException;
import com.lunita.shop.lunita_ecommerce.model.Order;
import com.lunita.shop.lunita_ecommerce.model.OrderItem;
import com.lunita.shop.lunita_ecommerce.model.Product;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.OrderRepository;
import com.lunita.shop.lunita_ecommerce.repository.ProductRepository;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Order createOrder(OrderRequest orderRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", userEmail));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(Order.Status.CREATED);
        order.setItems(new ArrayList<>());

        for (OrderItemRequest itemRequest : orderRequest.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", itemRequest.productId()));

            if (product.getStock() < itemRequest.quantity()) {
                throw new InsufficientStockException(
                        product.getName(),
                        itemRequest.quantity(),
                        product.getStock()
                );
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setOrder(order);

            order.getItems().add(orderItem);

            product.setStock(product.getStock() - itemRequest.quantity());
            productRepository.save(product);
        }

        order.calculateTotal();
        return orderRepository.save(order);
    }

    public Page<Order> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    public Page<Order> getAllOrders(Pageable pageable, Order.Status status,
                                    LocalDate startDate, LocalDate endDate) {

        if (status != null && startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
            return orderRepository.findByStatusAndCreatedAtBetween(status, startDateTime, endDateTime, pageable);
        } else if (status != null) {
            return orderRepository.findByStatus(status, pageable);
        } else if (startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
            return orderRepository.findByCreatedAtBetween(startDateTime, endDateTime, pageable);
        } else {
            return orderRepository.findAll(pageable);
        }
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Optional<Order> getUserOrderById(Long orderId, Long userId) {
        return orderRepository.findByIdAndUserId(orderId, userId);
    }

    @Transactional
    public Order updateOrderStatus(Long id, Order.Status newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));

        Order.Status oldStatus = order.getStatus();

        validateStatusTransition(oldStatus, newStatus);

        order.setStatus(newStatus);

        handleStockChanges(order, oldStatus, newStatus);

        return orderRepository.save(order);
    }

    private void validateStatusTransition(Order.Status oldStatus, Order.Status newStatus) {
        if (oldStatus == Order.Status.CANCELLED || oldStatus == Order.Status.DELIVERED) {
            throw new InvalidStatusTransitionException(
                    String.format("No se puede modificar un pedido en estado %s", oldStatus)
            );
        }

        if (oldStatus == Order.Status.PAID && newStatus == Order.Status.CREATED) {
            throw new InvalidStatusTransitionException(
                    "No se puede revertir un pedido pagado a estado creado"
            );
        }
    }

    private void handleStockChanges(Order order, Order.Status oldStatus, Order.Status newStatus) {
        if (newStatus == Order.Status.CANCELLED && oldStatus == Order.Status.CREATED) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        } else if (newStatus == Order.Status.CANCELLED && oldStatus == Order.Status.PAID) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
    }

    public long countOrdersByStatus(Order.Status status) {
        return orderRepository.countByStatus(status);
    }

    public BigDecimal getTotalRevenue(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        return orderRepository.getTotalRevenueBetweenDates(startDateTime, endDateTime);
    }
}