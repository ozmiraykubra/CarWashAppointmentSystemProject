package com.carwash.api.repository;

import com.carwash.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByRole(com.carwash.api.enums.Role role);
    boolean existsByEmail(String email);
}
