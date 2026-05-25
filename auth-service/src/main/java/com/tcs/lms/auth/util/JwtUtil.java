package com.tcs.lms.auth.util;

import com.tcs.lms.auth.exception.InvalidTokenException;
import com.tcs.lms.auth.exception.TokenExpiredException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/**
 * Stateless JWT engine for access tokens (spec AUTH-01 / AUTH-03).
 *
 * <p>Access tokens are short-lived (15 min by default) and carry the staff
 * identity as the subject plus a {@code role} claim. They are validated on the
 * fast path by signature + expiry alone (no DB hit), which is what lets the
 * Gateway validate cheaply on every request.</p>
 *
 * <p>The signing secret is supplied via configuration ({@code jwt.secret}). It
 * must be a Base64-encoded value of at least 256 bits for HS256.</p>
 */
@Slf4j
@Component
public class JwtUtil {

    private final String base64Secret;
    private final long accessTokenValidityMs;
    private final String issuer;

    private SecretKey signingKey;

    public JwtUtil(
            @Value("${jwt.secret}") String base64Secret,
            @Value("${jwt.access-token-validity-ms:900000}") long accessTokenValidityMs,
            @Value("${jwt.issuer:lms-auth-service}") String issuer) {
        this.base64Secret = base64Secret;
        this.accessTokenValidityMs = accessTokenValidityMs;
        this.issuer = issuer;
    }

    @PostConstruct
    void init() {
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JWT signing key initialised (access-token validity = {} ms)", accessTokenValidityMs);
    }

    /**
     * Generate a signed access token for the given staff identity.
     *
     * @param staffId the subject (staff member id)
     * @param role    the effective role claim (ADMIN / LIBRARIAN / MANAGER)
     * @return a signed compact JWT string
     */
    public String generateAccessToken(String staffId, String role) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(accessTokenValidityMs);
        return Jwts.builder()
                .issuer(issuer)
                .subject(staffId)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /** The instant at which a token generated now would expire. */
    public Instant getAccessTokenExpiry() {
        return Instant.now().plusMillis(accessTokenValidityMs);
    }

    /**
     * Parse and validate a token, returning its claims.
     *
     * @throws TokenExpiredException if the token has expired
     * @throws InvalidTokenException if the token is malformed or the signature
     *                               does not verify
     */
    public Claims parseAndValidate(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    /** Extract the staffId (subject) from a validated token. */
    public String extractStaffId(String token) {
        return parseAndValidate(token).getSubject();
    }

    /** Extract the role claim from a validated token. */
    public String extractRole(String token) {
        return parseAndValidate(token).get("role", String.class);
    }
}
