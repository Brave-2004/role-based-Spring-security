package G50.pdp.security;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.impl.DefaultClaims;
import io.jsonwebtoken.security.Keys;
import lombok.Builder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JWTService {
    private static final String JWT_SECRET = "50067df0-e941-4f49-9606-fbf09981b6b2";
    public String generateToken(String username) {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());

        String token = Jwts.builder()
                .subject(username)
                .claim("role", "ADMIN")
                .claim("randomId", UUID.randomUUID().toString())
                .expiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .signWith(key)
                .compact();
    return token;
    }


    public String parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());

        DefaultClaims payload =(DefaultClaims) Jwts.parser()
                .verifyWith(key)
                .build()
                .parse(token)
                .getPayload();

        return payload.getSubject();

    }
}
