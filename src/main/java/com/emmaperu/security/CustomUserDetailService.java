package com.emmaperu.security;

import com.emmaperu.domain.entity.Usuario;
import com.emmaperu.domain.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Carga las credenciales de un {@link Usuario} para Spring Security.
 * El correo electrónico es el identificador de acceso, por lo que
 * {@link UserDetailsService#loadUserByUsername(String)} recibe el email.
 * Las banderas {@code active} y {@code accountLocked} se traducen a las
 * comprobaciones estándar de cuenta habilitada y no bloqueada; el incremento de
 * intentos fallidos y la política de desbloqueo aún no están implementados.
 */
@Component
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {
    private final IUsuarioRepository repository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no registrado"));
        return new User(
                usuario.getEmail(),
                usuario.getPasswordHash(),
                usuario.isActive(),
                true,
                true,
                !usuario.isAccountLocked(),
                usuario.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority(r.getName()))
                        .toList()
        );
    }
}
