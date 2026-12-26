package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
class AuthServiceTest {
    @Autowired
    private AuthService service;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private AppUserRepository repository;

    @Test
    void registerShouldStoreHashInsteadOfPassword() {
        AuthResponse response = service.register(new Credentials(" Lina ", "einkaufen123"));
        var saved = ArgumentCaptor.forClass(AppUser.class);
        verify(repository).save(saved.capture());
        assertEquals("lina", saved.getValue().getUsername());
        assertNotEquals("einkaufen123", saved.getValue().getPasswordHash());
        assertTrue(passwordEncoder.matches("einkaufen123", saved.getValue().getPasswordHash()));
        assertEquals("lina", jwtDecoder.decode(response.token()).getSubject());
    }

    @Test
    void registerWithTakenNameShouldThrow409() {
        doReturn(Optional.of(new AppUser("lina", "hash"))).when(repository).findByUsername("lina");
        var exception = assertThrows(ResponseStatusException.class,
                () -> service.register(new Credentials("Lina", "einkaufen123")));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void registerWithBadPasswordShouldThrow400() {
        // Zu kurz, zu lang und zu viele Bytes (ein ü zählt doppelt)
        for (String password : new String[]{"kurz", "a".repeat(73), "ü".repeat(37)}) {
            var exception = assertThrows(ResponseStatusException.class,
                    () -> service.register(new Credentials("lina", password)));
            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        }
        verify(repository, never()).save(any());
    }

    @Test
    void loginShouldReturnTokenWithUsername() {
        var lina = new AppUser("lina", passwordEncoder.encode("einkaufen123"));
        doReturn(Optional.of(lina)).when(repository).findByUsername("lina");
        AuthResponse response = service.login(new Credentials("Lina", "einkaufen123"));
        assertEquals("lina", jwtDecoder.decode(response.token()).getSubject());
    }

    @Test
    void loginWithWrongPasswordOrUnknownNameShouldThrow401() {
        var lina = new AppUser("lina", passwordEncoder.encode("einkaufen123"));
        doReturn(Optional.of(lina)).when(repository).findByUsername("lina");
        for (var credentials : new Credentials[]{new Credentials("lina", "falsch"), new Credentials("ali", "einkaufen123")}) {
            var exception = assertThrows(ResponseStatusException.class, () -> service.login(credentials));
            assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        }
    }
}
