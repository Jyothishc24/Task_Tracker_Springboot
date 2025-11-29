package com.example.tasktracker_service.Jwt;

import java.security.Key;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Component;

import com.example.tasktracker_service.Entity.Roles;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
@Component
public class JwtUtil {
	
	private static final String SECRET_KEY="SecretKeyOfTaskTracker@998877665544";
	private static final long EXPIRATION_TIME=60*60*1000;
	private final static Key key=Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
	
	public static String generateToken(int userId,List<Roles> roles) {
		List<String> roleNames=roles.stream().map(Roles::getName).toList();
		return Jwts.builder()
				.setSubject(String.valueOf(userId))
				.claim("roles", roleNames)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
				.signWith(key,SignatureAlgorithm.HS256)
				.compact();
	}
	
	public static int extractUserId(String token) {
		return Integer.parseInt(Jwts.parserBuilder().setSigningKey(key).build()
				.parseClaimsJws(token).getBody().getSubject());
	}
	
	public static List<String> extractRoles(String token) {
		return (List<String>) Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody()
				.get("roles");
	}
	
	public static boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

}
