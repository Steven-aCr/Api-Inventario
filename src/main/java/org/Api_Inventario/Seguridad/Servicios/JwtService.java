
package org.Api_Inventario.Seguridad.Servicios;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    private static final long DURACION_TOKEN =
            8L * 60 * 60 * 1000;

    public String getToken(Usuario usuario) {

        HashMap<String, Object> extraClaims = new HashMap<>();

        extraClaims.put(
                "rol",
                List.of(usuario.getRol().getNombre())
        );

        return generarToken(extraClaims, usuario);
    }

    private String generarToken(
            HashMap<String, Object> extraClaims,
            UserDetails usuario) {

        Date fechaActual = new Date();

        Date fechaExpiracion = new Date(
                fechaActual.getTime() + DURACION_TOKEN
        );

        return Jwts.builder()
                .claims(extraClaims)
                .subject(usuario.getUsername())
                .issuedAt(fechaActual)
                .expiration(fechaExpiracion)
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {

        byte[] keyBytes =
                Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims getAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsernameFromToken(String token) {

        return getClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        if (userDetails == null || !userDetails.isEnabled()) {
            return false;
        }

        String login = getUsernameFromToken(token);

        return login != null
                && login.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }

    public <T> T getClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        Claims claims = getAllClaims(token);

        return claimsResolver.apply(claims);
    }

    private boolean isTokenExpired(String token) {

        Date expiration =
                getClaim(token, Claims::getExpiration);

        return expiration == null
                || expiration.before(new Date());
    }
}
