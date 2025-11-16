package com.example.tasktracker_service.Jwt;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpReq = (HttpServletRequest) request;
		
		String path = httpReq.getRequestURI();

        // ✅ Public endpoints that don’t need JWT
        if (path.equals("/users/register") ||
            path.equals("/users/login") ||
            path.startsWith("/users/verify")) {
            chain.doFilter(request, response);
            return;
        }
		
		String authHeader = httpReq.getHeader("Authorization");
		
		if (authHeader!=null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);
			
			if(JwtUtil.validateToken(token)) {
				int userId=JwtUtil.extractUserId(token);
				List<String> roles=JwtUtil.extractRoles(token);
				UsernamePasswordAuthenticationToken authentication = 
						new UsernamePasswordAuthenticationToken(userId, 
								null,
								roles.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList()));
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		}
		
		chain.doFilter(request, response);
	}

}
