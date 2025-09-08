package com.example.healthcaresystem.Config;

import com.example.healthcaresystem.Token.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final TokenRepository tokenRepository;

    @Override
    public void logout(HttpServletRequest request,
                       HttpServletResponse response,
                       Authentication authentication) {

        final String authHeader = request.getHeader("Authorization");
        System.out.println("Logout attempt - Auth header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("No valid auth header found");
            return;
        }

        final String jwt = authHeader.substring(7).trim(); // remove "Bearer " and extra spaces
        System.out.println("Extracted JWT: " + jwt);

        // Find the token in DB regardless of expired/revoked
        var storedToken = tokenRepository.findByToken(jwt).orElse(null);

        if (storedToken != null) {
            System.out.println("Token found in database - Current status: expired=" +
                    storedToken.isExpired() + ", revoked=" + storedToken.isRevoked());

            // Mark token as expired and revoked
            storedToken.setExpired(true);
            storedToken.setRevoked(true);

            tokenRepository.save(storedToken);

            System.out.println("Token updated - New status: expired=" +
                    storedToken.isExpired() + ", revoked=" + storedToken.isRevoked());

            SecurityContextHolder.clearContext();
            System.out.println("Security context cleared");
        } else {
            System.out.println("Token not found in database!");
        }
    }
}
