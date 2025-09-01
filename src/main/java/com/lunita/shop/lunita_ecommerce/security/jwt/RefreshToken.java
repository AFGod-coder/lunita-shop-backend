package com.lunita.shop.lunita_ecommerce.security.jwt;

import com.lunita.shop.lunita_ecommerce.model.User;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Instant expiryDate;

    private boolean revoked;

    @PrePersist
    public void prePersist() {
        if (expiryDate == null) {
            expiryDate = Instant.now().plusSeconds(604800); // 7 días
        }
        if (!revoked) {
            revoked = false;
        }
    }
}