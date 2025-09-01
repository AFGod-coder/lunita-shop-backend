package com.lunita.shop.lunita_ecommerce.repository;

import com.lunita.shop.lunita_ecommerce.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(User.Role role);
    Page<User> findByEmailContainingOrFullNameContaining(String email, String fullName, Pageable pageable);
    Page<User> findByRole(User.Role role, Pageable pageable);
}