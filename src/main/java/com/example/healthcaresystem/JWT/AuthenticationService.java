package com.example.healthcaresystem.JWT;

import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.Token.Token;
import com.example.healthcaresystem.Token.TokenRepository;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user by admin - NO TOKEN GENERATION
     * This method is used when admin creates doctor/patient accounts
     */
    public void register(String email, String password, Role role, Long roleEntityId) {
        if (role.toString().compareToIgnoreCase("doctor") != 0 &&
                role.toString().compareToIgnoreCase("admin") != 0 &&
                role.toString().compareToIgnoreCase("patient") != 0) {
            throw new IllegalArgumentException("this role doesn't exist");
        }

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role)
                .roleId(roleEntityId)
                .build();

        userRepository.save(user);
        // NO token generation here - this prevents interference with admin's session
    }

    /**
     * Register a user with token generation (for self-registration if needed)
     */
    public String registerWithToken(String email, String password, Role role, Long roleEntityId) {
        if (role.toString().compareToIgnoreCase("doctor") != 0 &&
                role.toString().compareToIgnoreCase("admin") != 0 &&
                role.toString().compareToIgnoreCase("patient") != 0) {
            throw new IllegalArgumentException("this role doesn't exist");
        }

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role)
                .roleId(roleEntityId)
                .build();

        User savedUser = userRepository.save(user);

        // Generate JWT token
        String token = jwtService.generateToken(user);

        // Save token
        saveUserToken(savedUser, token);

        return token;
    }

    /**
     * Authenticate existing user and return JWT
     */
    public String authenticate(String email, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = userRepository.findByEmail(email).orElseThrow();

        // Revoke previous tokens
        revokeAllUserTokens(user);

        // Generate new token
        String token = jwtService.generateToken(user);

        // Save token
        saveUserToken(user, token);

        return token;
    }

    // Save token for user
    private void saveUserToken(User user, String token) {
        Token t = Token.builder()
                .user(user)
                .token(token)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(t);
    }

    // Revoke all active tokens for user
    private void revokeAllUserTokens(User user) {
        var validTokens = tokenRepository.findAllValidTokenByUser(user.getId());
        validTokens.forEach(t -> {
            t.setExpired(true);
            t.setRevoked(true);
        });
        tokenRepository.saveAll(validTokens);
    }
}