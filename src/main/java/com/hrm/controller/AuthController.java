package com.hrm.controller;

import com.hrm.dto.JwtResponse;
import com.hrm.dto.LoginRequest;
import com.hrm.model.User;
import com.hrm.security.CustomUserDetailsService;
import com.hrm.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            String loginIdentifier = request.getLoginIdentifier();
            
            // Authenticate using the flexible identifier
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginIdentifier, request.getPassword())
            );

            // Load user details using the flexible identifier
            final UserDetails userDetails = userDetailsService.loadUserByUsername(loginIdentifier);
            
            // Generate JWT token using the actual username from UserDetails
            final String jwt = jwtUtil.generateToken(userDetails.getUsername());

            return ResponseEntity.ok(new JwtResponse(jwt));
        } catch (Exception e) {
            // Return appropriate error message for authentication failures
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Authentication failed");
            errorResponse.put("message", "Invalid username/email or password");
            return ResponseEntity.status(401).body(errorResponse);
        }
    }
    @GetMapping("/verify")
    public ResponseEntity<?> getCurrentUser(){
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body("User not authenticated");
            }
            
            // Get the username from authentication
            String username = authentication.getName();
            
            // Load full user details to get both username and email
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            User user = (User) userDetails;
            
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());
            userInfo.put("status", user.getStatus());
            userInfo.put("authorities", authorities.stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList()));
            userInfo.put("authenticated", authentication.isAuthenticated());

            return ResponseEntity.ok(userInfo);
        }catch (Exception e){
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}
