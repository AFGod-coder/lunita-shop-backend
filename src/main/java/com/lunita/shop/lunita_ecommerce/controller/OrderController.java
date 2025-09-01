package com.lunita.shop.lunita_ecommerce.controller;

import com.lunita.shop.lunita_ecommerce.dto.Order.OrderRequest;
import com.lunita.shop.lunita_ecommerce.dto.Order.OrderResponse;
import com.lunita.shop.lunita_ecommerce.model.Order;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.repository.UserRepository;
import com.lunita.shop.lunita_ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Parameter;
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Órdenes", description = "Endpoints para gestión de pedidos")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @Operation(
            summary = "Crear nueva orden",
            description = "Crea una nueva orden para el usuario autenticado. Requiere rol CUSTOMER o ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de orden inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest orderRequest,
            @Parameter(hidden = true) Authentication authentication) {

        String userEmail = authentication.getName();
        Order newOrder = orderService.createOrder(orderRequest, userEmail);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(newOrder.getId())
                .toUri();

        return ResponseEntity.created(location).body(OrderResponse.fromOrder(newOrder));
    }

    @Operation(
            summary = "Obtener órdenes",
            description = "Obtiene lista paginada de órdenes. ADMIN ve todas, CUSTOMER solo las propias"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Órdenes obtenidas exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @Parameter(hidden = true) Authentication authentication,
            @Parameter(description = "Filtrar por estado de orden", example = "CREATED")
            @RequestParam(required = false) Order.Status status,

            @Parameter(description = "Fecha de inicio para filtrar (formato: YYYY-MM-DD)", example = "2024-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "Fecha de fin para filtrar (formato: YYYY-MM-DD)", example = "2024-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

            @ParameterObject Pageable pageable) {

        Page<Order> ordersPage;

        if (isAdmin(authentication)) {
            ordersPage = orderService.getAllOrders(pageable, status, startDate, endDate);
        } else {
            User currentUser = getAuthenticatedUser(authentication);
            ordersPage = orderService.getUserOrders(currentUser.getId(), pageable);
        }

        return ResponseEntity.ok(ordersPage.map(OrderResponse::fromOrder));
    }

    @Operation(
            summary = "Obtener orden por ID",
            description = "Obtiene una orden específica por su ID. ADMIN puede ver cualquier orden, CUSTOMER solo las propias"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<OrderResponse> getOrder(
            @Parameter(description = "ID de la orden", example = "1")
            @PathVariable Long id,

            @Parameter(hidden = true) Authentication authentication) {

        Optional<Order> orderOptional;

        if (isAdmin(authentication)) {
            orderOptional = orderService.getOrderById(id);
        } else {
            User currentUser = getAuthenticatedUser(authentication);
            orderOptional = orderService.getUserOrderById(id, currentUser.getId());
        }

        return orderOptional
                .map(order -> ResponseEntity.ok(OrderResponse.fromOrder(order)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Actualizar estado de orden",
            description = "Actualiza el estado de una orden. Solo disponible para ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
            @ApiResponse(responseCode = "409", description = "Estado inválido o conflicto de stock")
    })
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @Parameter(description = "ID de la orden", example = "1")
            @PathVariable Long id,

            @Parameter(description = "Nuevo estado de la orden", example = "PAID", required = true)
            @RequestParam Order.Status status) {

        Order updatedOrder = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(OrderResponse.fromOrder(updatedOrder));
    }

    @Operation(
            summary = "Contar órdenes por estado",
            description = "Obtiene estadísticas del número de órdenes por estado. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conteo exitoso"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping("/stats/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getOrdersCountByStatus(
            @Parameter(description = "Estado de la orden para filtrar", example = "PAID", required = true)
            @RequestParam Order.Status status) {

        long count = orderService.countOrdersByStatus(status);
        return ResponseEntity.ok(count);
    }

    @Operation(
            summary = "Obtener ingresos totales",
            description = "Obtiene los ingresos totales en un rango de fechas. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ingresos calculados exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping("/stats/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, BigDecimal>> getRevenue(
            @Parameter(description = "Fecha de inicio (formato: YYYY-MM-DD)", example = "2024-01-01", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "Fecha de fin (formato: YYYY-MM-DD)", example = "2024-12-31", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        BigDecimal revenue = orderService.getTotalRevenue(startDate, endDate);
        return ResponseEntity.ok(Map.of("revenue", revenue));
    }

    private User getAuthenticatedUser(Authentication authentication) {
        String userEmail = authentication.getName();
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + userEmail));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}