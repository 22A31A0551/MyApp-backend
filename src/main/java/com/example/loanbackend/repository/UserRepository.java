package com.example.loanbackend.repository;

import com.example.loanbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query(value = "SELECT * FROM users WHERE phone = :phone ORDER BY id DESC LIMIT 1", nativeQuery = true)
    Optional<User> findByPhone(@Param("phone") String phone);

    Optional<User> findByPhoneAndPassword(String phone, String password);

    boolean existsByPhone(String phone);
}