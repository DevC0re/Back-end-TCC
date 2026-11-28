package com.devcore.medup.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${medup.jwt.ttl-seconds:86400}") private long ttl;
    public String gerarToken(String email, UUID id,long version){
        return Jwts.builder()
                .setSubject(email)
                .claim("id", id.toString())
                .claim("sv",version)
                .setIssuedAt(new java.util.Date())
                .setExpiration(java.util.Date.from(java.time.Instant.now().plusSeconds(ttl)))
                .signWith(SignatureAlgorithm.HS256,SECRET)
                .compact();
    }

    public boolean validSession(String token,com.devcore.medup.entities.UserEntity user) {
        var claims=Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
        var version=claims.get("sv");
        return claims.getExpiration()!=null && version instanceof Number && ((Number)version).longValue()==user.getSessionVersion() && user.getId().toString().equals(claims.get("id"));
    }
    public String pegarEmail(String token){
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
