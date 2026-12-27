package com.example.apitaller.controllers;

import com.example.apitaller.dto.LoginRequest;
import com.example.apitaller.dto.RegisterRequest;
import com.example.apitaller.entities.Rol;
import com.example.apitaller.entities.Usuario;
import com.example.apitaller.repositories.UsuarioRepository;
import com.example.apitaller.services.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.email().trim().toLowerCase(),
                            loginRequest.password()
                    )
            );

            String email = authentication.getName();
            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("Usuario no encontrado tras autenticar"));

            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            String token = jwtService.generateToken(usuario.getEmail());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("token", token);
            body.put("type", "Bearer");
            body.put("email", usuario.getEmail());
            body.put("roles", roles);

            return ResponseEntity.ok(body);
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales no válidas"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();

        if (!request.password().equals(request.password2())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Las contraseñas no coinciden"));
        }

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ya existe un usuario registrado con ese email"));
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.ROLE_USER.name());

        Usuario guardado = usuarioRepository.save(usuario);

        List<String> roles = List.of(Rol.ROLE_USER.name());
        String token = jwtService.generateToken(guardado.getEmail());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", guardado.getId());
        body.put("nombre", guardado.getNombre());
        body.put("apellidos", guardado.getApellidos());
        body.put("email", guardado.getEmail());
        body.put("roles", roles);
        body.put("token", token);

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}