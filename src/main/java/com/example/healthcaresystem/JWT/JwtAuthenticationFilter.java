package com.example.healthcaresystem.JWT;

import com.example.healthcaresystem.Token.TokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
// this extend makes sure that this filter runs once per request.
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    // this attribute to load user info from the database.
    private final TokenRepository tokenRepository;

    // THIS METHOD THAT RUNS ONCE PER REQUEST
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        // here we want to check if this is the request then we don't need to validate
        // because these requests create tokens alone.
        if (request.getServletPath().contains("/api/v1/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        // extracting header.
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // now we check if the header exists and has Bearer or the value is not a token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7); // after the bearer.

        try {
            userEmail = jwtService.extractUsername(jwt);
        } catch (Exception e) {
            // if token is invalid/malformed, skip authentication and continue
            filterChain.doFilter(request, response);
            return;
        }

        // now we have to check that there is userEmail but has not been authenticated yet.
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
            // this line fetches all the info needed by email.

            // now we need to check if token is valid in database (not revoked/expired)
            var isTokenValid = tokenRepository.findByToken(jwt)
                    .map(t -> !t.isExpired() && !t.isRevoked())
                    .orElse(false);

            // if token is valid then we need to set authentication.
            // null is the password
            if (jwtService.isTokenValid(jwt, userDetails) && isTokenValid) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                // and by this we save the authenticated user in security context.
                // so from now on spring knows that the user is authenticated and has their roles.
            }
        }

        filterChain.doFilter(request, response);
    }
}
