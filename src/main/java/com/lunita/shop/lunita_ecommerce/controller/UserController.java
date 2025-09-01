package com.lunita.shop.lunita_ecommerce.controller;

import com.lunita.shop.lunita_ecommerce.dto.User.UserRequest;
import com.lunita.shop.lunita_ecommerce.dto.User.UserResponse;
import com.lunita.shop.lunita_ecommerce.model.User;
import com.lunita.shop.lunita_ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Endpoints para gestión de usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Obtener todos los usuarios",
            description = "Obtiene lista paginada de todos los usuarios. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuarios obtenidos exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @Parameter(description = "Número de página", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Tamaño de página", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Campo para ordenar", example = "email")
            @RequestParam(defaultValue = "email") String sortBy,

            @Parameter(description = "Dirección de ordenamiento", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<User> users = userService.getAllUsers(pageable);
        Page<UserResponse> response = users.map(UserResponse::fromUser);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Obtener usuario por ID",
            description = "Obtiene un usuario específico por su ID. ADMIN puede ver cualquier usuario, CUSTOMER solo su propio perfil"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #id == principal.id)")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID del usuario", example = "1", required = true)
            @PathVariable Long id) {

        Optional<User> user = userService.getUserById(id);
        return user.map(u -> ResponseEntity.ok(UserResponse.fromUser(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Obtener usuario por email",
            description = "Obtiene un usuario específico por su email. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserByEmail(
            @Parameter(description = "Email del usuario", example = "usuario@ejemplo.com", required = true)
            @PathVariable String email) {

        Optional<User> user = userService.getUserByEmail(email);
        return user.map(u -> ResponseEntity.ok(UserResponse.fromUser(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Crear usuario",
            description = "Crea un nuevo usuario. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o email ya existe"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        try {
            User user = userService.createUser(userRequest);
            return ResponseEntity.ok(UserResponse.fromUser(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza un usuario existente. ADMIN puede actualizar cualquier usuario, CUSTOMER solo su propio perfil"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #id == principal.id)")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID del usuario", example = "1", required = true)
            @PathVariable Long id,

            @Valid @RequestBody UserRequest userRequest) {

        try {
            User user = userService.updateUser(id, userRequest);
            return ResponseEntity.ok(UserResponse.fromUser(user));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario eliminado exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID del usuario", example = "1", required = true)
            @PathVariable Long id) {

        try {
            userService.deleteUser(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(
            summary = "Buscar usuarios",
            description = "Busca usuarios por texto. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Búsqueda exitosa"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @Parameter(description = "Texto de búsqueda", example = "juan", required = true)
            @RequestParam String query,

            @Parameter(description = "Número de página", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Tamaño de página", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userService.searchUsers(query, pageable);
        Page<UserResponse> response = users.map(UserResponse::fromUser);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Obtener usuarios por rol",
            description = "Obtiene usuarios filtrados por rol. Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuarios obtenidos exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserResponse>> getUsersByRole(
            @Parameter(description = "Rol para filtrar", example = "CUSTOMER", required = true)
            @PathVariable User.Role role,

            @Parameter(description = "Número de página", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Tamaño de página", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userService.getUsersByRole(role, pageable);
        Page<UserResponse> response = users.map(UserResponse::fromUser);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Estadísticas de usuarios",
            description = "Obtiene estadísticas de usuarios (totales, por rol). Solo ADMIN"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Permisos insuficientes")
    })
    @GetMapping("/stats/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserStatsResponse> getUserStats() {
        long totalUsers = userService.getAllUsers(Pageable.unpaged()).getTotalElements();
        long userCount = userService.countUsersByRole(User.Role.CUSTOMER);
        long adminCount = userService.countUsersByRole(User.Role.ADMIN);

        UserStatsResponse stats = new UserStatsResponse(totalUsers, userCount, adminCount);
        return ResponseEntity.ok(stats);
    }

    @Schema(description = "Respuesta de estadísticas de usuarios")
    public record UserStatsResponse(
            @Schema(description = "Total de usuarios", example = "150")
            long totalUsers,

            @Schema(description = "Número de usuarios con rol CUSTOMER", example = "140")
            long userCount,

            @Schema(description = "Número de usuarios con rol ADMIN", example = "10")
            long adminCount) {}
}