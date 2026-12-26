package demo.invoices.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
class AuthController {
    record Login(@NotBlank @Size(max = 50) String username, @NotBlank @Size(max = 72) String password) {}
    record Token(String token, String username, AppUser.Role role) {}

    private final AppUserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Duration lifetime;

    AuthController(AppUserRepository users, PasswordEncoder passwords, JwtEncoder encoder,
            @Value("${app.jwt-hours}") long hours) {
        this.users = users;
        this.passwords = passwords;
        this.encoder = encoder;
        this.lifetime = Duration.ofHours(hours);
    }

    @PostMapping("/login")
    Token login(@Valid @RequestBody Login login) {
        AppUser user = users.findByUsername(login.username())
                .filter(u -> passwords.matches(login.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(token, user.getUsername(), user.getRole());
    }
}
