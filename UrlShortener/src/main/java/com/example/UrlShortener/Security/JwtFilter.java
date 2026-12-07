package com.example.UrlShortener.Security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter{
    
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException{

        //Get Authorization header
        String authHeader = request.getHeader("Authorization");

        //Check if it starts with "Bearer"
        if(authHeader == null || !authHeader.startsWith("Bearer "))
        {
            chain.doFilter(request, response);
            return;
        }

        //Extract token
        String token = authHeader.substring(7);
        
        //Validate token
        try
        {
           if(jwtUtil.isTokenValid(token))
            {
                String username = jwtUtil.extractUserName(token);
                String role = jwtUtil.extractRole(token);

                //Tell Spring Security this user is authenticated
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        username,
                        null, 
                        List.of(new SimpleGrantedAuthority(role))
                    );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } 
        }
        catch(Exception e)
        {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return;
        }
        chain.doFilter(request, response);

    }

}
