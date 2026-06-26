package com.traffic.service;

import com.traffic.exception.BadRequestException;
import com.traffic.exception.ResourceNotFoundException;
import com.traffic.model.Role;
import com.traffic.model.User;
import com.traffic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Self-registration is restricted to the USER role (enforced by the caller). */
    public User register(String username, String rawPassword, String fullName, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username already taken: " + username);
        }
        User user = new User(username, passwordEncoder.encode(rawPassword), fullName, role);
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
}
