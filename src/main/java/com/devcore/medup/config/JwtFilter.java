package com.devcore.medup.config;

import com.devcore.medup.services.CustomUserDetailsService;
import com.devcore.medup.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter{

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final com.devcore.medup.repositories.UserRepository users;

    public JwtFilter(JwtService jwtService, UserDetailsService userDetailsService,com.devcore.medup.repositories.UserRepository users) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService; this.users=users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain
                                    )
        throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")){
            String token = header.substring(7);
            try {
                String email = jwtService.pegarEmail(token);
                UserDetails user = userDetailsService.loadUserByUsername(email);
                var account=users.findByEmailIgnoreCase(email).orElseThrow(()->new org.springframework.security.core.userdetails.UsernameNotFoundException("Conta não encontrada"));
                if (!user.isEnabled() || !jwtService.validSession(token,account)) {SecurityContextHolder.clearContext(); response.sendError(401); return;}
                if (user.isEnabled()) {
                    var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException | org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
                SecurityContextHolder.clearContext();
                response.sendError(401);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
