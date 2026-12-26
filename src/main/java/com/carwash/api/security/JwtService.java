package com.carwash.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import com.carwash.api.entity.User;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${application.jwt.secret}")
    private String secretKey;

    @Value("${application.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${application.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    public String generateAccessToken(User user) {
        return buildToken(user, "access", accessTokenExpiration);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, "refresh", refreshTokenExpiration);
    }

    private String buildToken(User user, String purpose, long expiration) {
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(user.getUsername())
                .claim("uid", user.getId())
                .claim("purpose", purpose)
                .claim("session", user.getSessionVersion())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token, String purpose) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(getSignInKey())
                    .require("purpose", purpose).build().parseClaimsJws(token).getBody();
            if (claims.getExpiration() == null || claims.getSubject() == null) {
                throw new BadCredentialsException("Geçersiz oturum.");
            }
            return claims;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BadCredentialsException("Geçersiz oturum.", ex);
        }
    }

    public void checkSession(Claims claims, User user) {
        if (!user.isEnabled() || !user.getId().equals(claims.get("uid", Long.class))
                || !Integer.valueOf(user.getSessionVersion()).equals(claims.get("session", Integer.class))) {
            throw new BadCredentialsException("Oturum sona erdi.");
        }
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
