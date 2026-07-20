package com.tnf.authservice.services;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tnf.authservice.dto.AuthRequest;
import com.tnf.authservice.dto.AuthResponse;
import com.tnf.authservice.entity.User;
import com.tnf.authservice.repository.UserRepository;
import com.tnf.authservice.util.JwtUtil;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // register user
    public User registerUser(User user) {
        logger.info("Registering user: {}", user.getUsername());

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", savedUser.getUsername());
        return savedUser;
    }

    public AuthResponse loginUser(AuthRequest authRequest) {
        logger.info("Logging in user: {}", authRequest.getUsername());

        Optional<User> userOptional = userRepository.findByUsername(authRequest.getUsername());
        if (userOptional.isEmpty()) {
            userOptional = userRepository.findByEmail(authRequest.getEmail());
        }
        if (userOptional.isEmpty()) {
            throw new RuntimeException(
                    "User not found with username or email: " + authRequest.getUsername());
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }
        if (!user.getEnabled()) {
            throw new RuntimeException("User account is disabled");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
        long expiresIn = jwtUtil.extractExpiration(token).getTime() - System.currentTimeMillis();
        logger.info("User logged in successfully: {}", user.getUsername());

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRoles(),
                expiresIn);
    }

    //private end points
    //get user profile by username
    public User getUserProfile(String username) {
        logger.info("Fetching user profile for: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public boolean validateToken(String token) {
        logger.info("Validating token");
        return jwtUtil.validateToken(token);
    }
    //get user by username(private)
    private User getUserByUsername(String username) {
        logger.info("Fetching user by username: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
    //get all users(admin only)
    public Iterable<User> getAllUsers() {
        return userRepository.findAll();

    }

}
