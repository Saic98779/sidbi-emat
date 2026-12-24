package org.emat.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT Authentication Filter Intercepts requests and validates JWT tokens from Authorization header
 *
 * <p>Login also stores the user in the HTTP session, so both the session and the token are checked
 * against the user's active flag on every request. That is what logs a disabled user out.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecretKey signingKey;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            @Value("${jwt.secret}") String jwtSecret, UserDetailsService userDetailsService) {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        endSessionIfUserDisabled(request);

        String authHeader = request.getHeader("Authorization");
        String cookieToken = extractTokenFromCookie(request);
        logger.debug("Processing request to: " + request.getRequestURI());
        logger.debug("Authorization header: " + (authHeader != null ? "Present" : "Not present"));
        logger.debug("Auth cookie: " + (cookieToken != null ? "Present" : "Not present"));

        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        } else if (cookieToken != null) {
            token = cookieToken;
        }

        if (token != null) {
            logger.debug("JWT token found, attempting to validate");

            try {
                Claims claims =
                        Jwts.parser()
                                .verifyWith(signingKey)
                                .build()
                                .parseSignedClaims(token)
                                .getPayload();

                String username = claims.getSubject();
                logger.debug("JWT token validated successfully for user: " + username);

                if (username != null
                        && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (userDetails.isEnabled()) {
                        // Create authentication token
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());

                        authToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        logger.debug("SecurityContext set for user: " + username);
                    } else {
                        // Continue unauthenticated, so public endpoints such as login still work
                        logger.debug("Ignoring JWT token of disabled user: " + username);
                    }
                }
            } catch (Exception e) {
                // Invalid token - continue without authentication
                logger.error("JWT validation failed: " + e.getMessage(), e);
            }
        }

        filterChain.doFilter(request, response);
    }

    /** Drops a login restored from the HTTP session if that user was since disabled or removed. */
    private void endSessionIfUserDisabled(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || isEnabled(authentication.getName())) {
            return;
        }
        logger.debug("Ending session of disabled user: " + authentication.getName());
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private boolean isEnabled(String username) {
        try {
            return userDetailsService.loadUserByUsername(username).isEnabled();
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }

    private String extractTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (AuthCookieProperties.AUTH_COOKIE_NAME.equals(cookie.getName())
                    && cookie.getValue() != null
                    && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
