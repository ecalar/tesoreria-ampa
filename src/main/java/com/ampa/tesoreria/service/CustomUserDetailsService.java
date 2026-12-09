package com.ampa.tesoreria.service;

import com.ampa.tesoreria.model.Usuario;
import com.ampa.tesoreria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        if (!usuario.isActivo()) {
            throw new UsernameNotFoundException("Usuario desactivado: " + username);
        }

        // El usuario "root" tiene authority ROOT; el resto, USER
        String rol = "root".equals(usuario.getUsername()) ? "ROOT" : "USER";

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getPassword())
                .roles(rol)  // .roles("ROOT") genera authority "ROLE_ROOT"
                .build();
    }
}