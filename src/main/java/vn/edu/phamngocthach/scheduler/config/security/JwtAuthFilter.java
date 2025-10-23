package vn.edu.phamngocthach.scheduler.config.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.edu.phamngocthach.scheduler.service.user.CustomUserDetailsService;
import vn.edu.phamngocthach.scheduler.util.JwtUtil;

import java.io.IOException;

/**
 * Extracts Bearer token, validates it and populates SecurityContext.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            final String token = authHeader.substring(7);

            if (!jwtUtil.validateToken(token)) {
                // invalid token -> proceed but not authenticated
                filterChain.doFilter(request, response);
                return;
            }

            String subject = jwtUtil.getSubject(token); // e.g. userId string
            if (subject == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // load UserDetails (by id or username depending your jwt)
            UserDetails userDetails = userDetailsService.loadUserById(Long.parseLong(subject));

            if (userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            filterChain.doFilter(request, response);

        } catch (JwtException ex) {
            // invalid token: respond 401 or continue as anonymous depending on policy
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader("Content-Type", "application/json");
            response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Do not filter auth endpoints, health, swagger, static resources etc.
        return path.startsWith("/api/auth") || path.startsWith("/actuator") || path.startsWith("/swagger");
    }
}

