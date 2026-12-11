package ITMS_API.controller;

import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ITMS_API.dto.ApiResponse;
import ITMS_API.dto.AuthResponse;
import ITMS_API.dto.LoginRequest;
import ITMS_API.dto.RegisterRequest;
import ITMS_API.entity.Role;
import ITMS_API.entity.User;
import ITMS_API.repositories.RoleRepository;
import ITMS_API.repositories.UserRepository;
import ITMS_API.security.JwtUtil;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsService userDetailsService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // ========================= LOGIN =========================

@PostMapping("/login")
public ResponseEntity<ApiResponse<AuthResponse>> login(
        @Valid @RequestBody LoginRequest request) {

    try {

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                    )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String jwt = jwtUtil.generateToken(
                userDetails.getUsername()
        );

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return ResponseEntity.ok(
                new ApiResponse<>(
                    true,
                    "Login successful",
                    new AuthResponse(
                        jwt,
                        userDetails.getUsername(),
                        roles
                    )
                )
        );

    } catch (BadCredentialsException ex) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>(
                    false,
                    "Invalid email or password",
                    null
                ));

    } catch (DisabledException ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>(
                    false,
                    "Account is disabled",
                    null
                ));

    } catch (LockedException ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>(
                    false,
                    "Account is locked",
                    null
                ));
    }
}


    // ========================= PUBLIC REGISTER (always USER) =========================
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "Email is already taken!", null));
        }

        String requestedRole = (request.getRole() != null)
                ? request.getRole().toUpperCase()
                : "USER";

        if ("ADMIN".equals(requestedRole)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false,
                            "You cannot self-register as ADMIN. Please contact an administrator.", null));
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new Role("USER")));

        saveUser(request.getEmail(), request.getPassword(), userRole);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true,
                        "User registered successfully with role: " + userRole.getName(), null));
    }

    // ========================= ADMIN REGISTER (ADMIN-only) =========================
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/register")
    public ResponseEntity<ApiResponse<String>> adminRegister(@Valid @RequestBody RegisterRequest request) {

        String requestedRole = (request.getRole() != null)
                ? request.getRole().toUpperCase()
                : "USER";

        if (!requestedRole.equals("USER") && !requestedRole.equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false,
                            "Role must be USER or ADMIN", null));
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "Email is already taken!", null));
        }

        Role role = roleRepository.findByName(requestedRole)
                .orElseGet(() -> roleRepository.save(new Role(requestedRole)));

        saveUser(request.getEmail(), request.getPassword(), role);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true,
                        "User created with role: " + role.getName() + " by ADMIN", null));
    }

    // ========================= WHO AM I =========================
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow();
        Map<String, Object> data = Map.of(
                "email", user.getEmail(),
                "roles", user.getRoles().stream().map(Role::getName).toList()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", data));
    }

    // ========================= Helper =========================
    private void saveUser(String email, String rawPassword, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRoles(Collections.singleton(role));
        userRepository.save(user);
    }
}