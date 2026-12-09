package com.ampa.tesoreria.service;

import com.ampa.tesoreria.model.Usuario;
import com.ampa.tesoreria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /** Lista todos los usuarios excepto root (para el panel de root) */
    public List<Usuario> listarUsuariosNoRoot() {
        return usuarioRepository.findAll().stream()
                .filter(u -> !"root".equals(u.getUsername()))
                .toList();
    }

    /** Cambia la contraseña de un usuario sin conocer la actual (solo root) */
    public void cambiarPassword(String username, String nuevaPassword) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + username));
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);
    }
}