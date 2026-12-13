package com.dev.ultron.service.security;

import com.dev.ultron.domain.personas.Persona;
import com.dev.ultron.domain.personas.Usuario;
import com.dev.ultron.repository.personas.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Usuario getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        if (username == null || username.isBlank() || "anonymousUser".equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Debe iniciar sesión");
        }
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario logueado"));
    }

    @Transactional(readOnly = true)
    public Usuario requireUsuarioConPersona() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        if (username == null || username.isBlank() || "anonymousUser".equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Debe iniciar sesión");
        }
        return usuarioRepository.findByUsernameWithPersona(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario logueado"));
    }

    /**
     * Persona del funcionario o del propietario vinculado al usuario de la sesión.
     */
    @Transactional(readOnly = true)
    public Persona personaLogueadaOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        if (username == null || username.isBlank() || "anonymousUser".equalsIgnoreCase(username)) {
            return null;
        }
        Usuario usuario = usuarioRepository.findByUsernameWithPersona(username)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario logueado"));
        if (usuario.getFuncionario() != null && usuario.getFuncionario().getPersona() != null) {
            return usuario.getFuncionario().getPersona();
        }
        if (usuario.getPropietario() != null && usuario.getPropietario().getPersona() != null) {
            return usuario.getPropietario().getPersona();
        }
        throw new IllegalArgumentException("El usuario logueado no tiene un funcionario ni un propietario asociado");
    }

    @Transactional(readOnly = true)
    public Persona requirePersonaLogueada() {
        Persona persona = personaLogueadaOrNull();
        if (persona == null) {
            throw new IllegalArgumentException("Debe iniciar sesión");
        }
        return persona;
    }
}
