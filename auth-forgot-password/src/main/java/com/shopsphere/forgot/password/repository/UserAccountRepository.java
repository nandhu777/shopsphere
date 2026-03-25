package com.shopsphere.forgot.password.repository;
import com.shopsphere.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}