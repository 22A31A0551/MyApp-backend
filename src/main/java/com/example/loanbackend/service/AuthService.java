package com.example.loanbackend.service;

import com.example.loanbackend.dto.AuthRequest;
import com.example.loanbackend.dto.AuthResponse;
import com.example.loanbackend.model.User;
import com.example.loanbackend.repository.UserRepository;
import com.example.loanbackend.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Transactional
    public String register(AuthRequest request) {
        if (request == null ||
                request.getPhone() == null || request.getPhone().trim().isEmpty() ||
                request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return "Phone and password are required ❌";
        }

        String phone = request.getPhone().trim();
        if (userRepository.existsByPhone(phone)) {
            return "User already exists ❌";
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword().trim()));
        userRepository.save(user);

        return "Registered successfully ✅";
    }

    @Transactional
    public Optional<AuthResponse> login(AuthRequest request) {
        if (request == null || request.getPhone() == null || request.getPassword() == null) {
            return Optional.empty();
        }

        String phone = request.getPhone().trim();
        String rawPassword = request.getPassword().trim();

        Optional<User> optionalUser = userRepository.findByPhone(phone);
        if (optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();
        if (!verifyAndUpgradePassword(user, rawPassword)) {
            return Optional.empty();
        }

        String token = jwtUtils.generateToken(user.getPhone());
        return Optional.of(new AuthResponse(token, user.getId(), user.getPhone(), "Login successful"));
    }

    private boolean verifyAndUpgradePassword(User user, String rawPassword) {
        String storedPassword = user.getPassword();
        if (storedPassword == null) {
            return false;
        }

        if (isBcryptHash(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        // Legacy plaintext password check for existing production users
        if (storedPassword.equals(rawPassword)) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            return true;
        }

        return false;
    }

    private boolean isBcryptHash(String password) {
        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}
