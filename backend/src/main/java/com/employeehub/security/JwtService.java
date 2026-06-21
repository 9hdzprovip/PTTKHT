package com.employeehub.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;
    public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-ms}") long expirationMs){
        this.key=Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)); this.expirationMs=expirationMs;
    }
    public String generateToken(UserDetails user, Map<String,Object> claims){
        Date now=new Date();
        return Jwts.builder().claims(claims).subject(user.getUsername()).issuedAt(now)
                .expiration(new Date(now.getTime()+expirationMs)).signWith(key).compact();
    }
    public String extractUsername(String token){ return extractClaim(token, Claims::getSubject); }
    public <T> T extractClaim(String token, Function<Claims,T> resolver){ return resolver.apply(parse(token)); }
    public boolean isValid(String token,UserDetails user){
        try { return extractUsername(token).equalsIgnoreCase(user.getUsername()) && parse(token).getExpiration().after(new Date()); }
        catch (JwtException|IllegalArgumentException e){ return false; }
    }
    private Claims parse(String token){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
