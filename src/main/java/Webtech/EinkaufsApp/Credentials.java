package Webtech.EinkaufsApp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Was das Frontend bei Registrierung und Login schickt
public record Credentials(@NotBlank @Size(max = 30) String username, @NotNull String password) {}
