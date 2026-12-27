
package com.example.apitaller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para registrar un nuevo usuario.
 */
public record RegisterRequest(

        // Email del usuario
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser válido")
        String email,

        // Contraseña del usuario con minimo de 6 caracteres
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password,

        // Repetición de la contraseña password 2 la misma que la 1, con 6 caracteres
        @NotBlank(message = "Debes repetir la contraseña")
        String password2

) {
    public String nombre() {
        return null;
    }

    public @NotBlank(message = "Los apellidos son obligatorios") String apellidos() {
        return null;
    }
}
