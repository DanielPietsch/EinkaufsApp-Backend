package Webtech.EinkaufsApp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Service
public class AuthService {

    private static final Duration TOKEN_LIFETIME = Duration.ofDays(7);

    @Autowired
    private AppUserRepository repo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtEncoder jwtEncoder;

    // Legt das Konto an und meldet es gleich an
    public AuthResponse register(Credentials credentials) {
        checkPassword(credentials.password());
        String username = normalize(credentials.username());
        if (repo.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Name ist schon vergeben");
        }
        repo.save(new AppUser(username, passwordEncoder.encode(credentials.password())));
        return new AuthResponse(username, createToken(username));
    }

    // Die Antwort verrät nicht, ob der Name oder das Passwort falsch war
    public AuthResponse login(Credentials credentials) {
        String username = normalize(credentials.username());
        return repo.findByUsername(username)
                .filter(user -> passwordEncoder.matches(credentials.password(), user.getPasswordHash()))
                .map(user -> new AuthResponse(username, createToken(username)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Name oder Passwort falsch"));
    }

    // "Lina " und "lina" sind dasselbe Konto
    private String normalize(String username) {
        return username.trim().toLowerCase();
    }

    // Nicht per @Size in Credentials: Spring schreibt abgelehnte Werte ins Log, also auch das Passwort.
    // Mehr als 72 Byte nimmt bcrypt nicht an.
    private void checkPassword(String password) {
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwort braucht 8 bis 72 Zeichen");
        }
    }

    // Das Token enthält den Namen und das Ablaufdatum. Die Signatur macht es fälschungssicher.
    private String createToken(String username) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_LIFETIME))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
