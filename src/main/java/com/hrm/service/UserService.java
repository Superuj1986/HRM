package com.hrm.service;

import com.hrm.dto.UserRequest;
import com.hrm.model.Role;
import com.hrm.model.User;
import com.hrm.repository.RoleRepository;
import com.hrm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    public User createUser(UserRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Set<Role> roles = req.getRoleIds() != null
                ? new HashSet<>(roleRepository.findAllById(req.getRoleIds()))
                : new HashSet<>();

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .email(req.getEmail())
                .phone(req.getPhone())
                .status(req.getStatus() != null ? req.getStatus() : User.UserStatus.ACTIVE)
                .roles(roles)
                .build();

        return userRepository.save(user);
    }

    public User updateUser(String id, UserRequest req) {
        return userRepository.findById(id).map(user -> {
            // Update username independently - check uniqueness only if username is being changed
            if (req.getUsername() != null && !req.getUsername().isEmpty()) {
                if (!req.getUsername().equals(user.getUsername()) && userRepository.existsByUsername(req.getUsername())) {
                    throw new RuntimeException("Username already exists");
                }
                user.setUsername(req.getUsername());
            }
            
            // Update email independently - check uniqueness only if email is being changed
            if (req.getEmail() != null && !req.getEmail().isEmpty()) {
                if (!req.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(req.getEmail())) {
                    throw new RuntimeException("Email already exists");
                }
                user.setEmail(req.getEmail());
            }
            
            if (req.getPassword() != null && !req.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(req.getPassword()));
            }
            if (req.getPhone() != null && !req.getPhone().isEmpty()) {
                user.setPhone(req.getPhone());
            }
            if (req.getStatus() != null) {
                user.setStatus(req.getStatus());
            }
            if (req.getRoleIds() != null) {
                Set<Role> roles = new HashSet<>(roleRepository.findAllById(req.getRoleIds()));
                user.setRoles(roles);
            }
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
    public User assignRoleToUser(String userId, String roleId) {
        Role dbRole = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        return userRepository.findById(userId).map(user -> {
            user.addRole(dbRole);
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User removeRoleFromUser(String userId, String roleId) {
        Role dbRole = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        return userRepository.findById(userId).map(user -> {
            user.removeRole(dbRole);
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found"));
    }
    public User getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Chưa đăng nhập");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(null);
        return user;
    }

    /**
     * Update only the username field, ensuring email field remains unchanged
     */
    public User updateUsername(String userId, String newUsername) {
        return userRepository.findById(userId).map(user -> {
            if (newUsername == null || newUsername.isEmpty()) {
                throw new RuntimeException("Username cannot be empty");
            }
            if (!newUsername.equals(user.getUsername()) && userRepository.existsByUsername(newUsername)) {
                throw new RuntimeException("Username already exists");
            }
            
            // Store original email to verify it doesn't change
            String originalEmail = user.getEmail();
            user.setUsername(newUsername);
            
            // Verify email field independence
            if (!originalEmail.equals(user.getEmail())) {
                throw new RuntimeException("Email field was unexpectedly modified during username update");
            }
            
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    /**
     * Update only the email field, ensuring username field remains unchanged
     */
    public User updateEmail(String userId, String newEmail) {
        return userRepository.findById(userId).map(user -> {
            if (newEmail == null || newEmail.isEmpty()) {
                throw new RuntimeException("Email cannot be empty");
            }
            if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new RuntimeException("Email already exists");
            }
            
            // Store original username to verify it doesn't change
            String originalUsername = user.getUsername();
            user.setEmail(newEmail);
            
            // Verify username field independence
            if (!originalUsername.equals(user.getUsername())) {
                throw new RuntimeException("Username field was unexpectedly modified during email update");
            }
            
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }
}
