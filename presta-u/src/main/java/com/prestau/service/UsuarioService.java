package com.prestau.service;

import com.prestau.domain.Rol;
import com.prestau.domain.Usuario;
import com.prestau.repository.RolRepository;
import com.prestau.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalArgumentException("Debe iniciar sesión para continuar.");
        }
        return usuarioRepository.findByUsernameAndActivoTrue(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado o inactivo."));
    }

    @Transactional
    public void registrar(Usuario usuario, String confirmar) {
        if (usuario.getPassword() == null || usuario.getPassword().length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos ocho caracteres.");
        }
        if (!usuario.getPassword().equals(confirmar)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe.");
        }
        if (usuario.getCorreo() != null && usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
        if (usuarioRepository.existsByIdentificacion(usuario.getIdentificacion())) {
            throw new IllegalArgumentException("La identificación ya está registrada.");
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setIdioma("es");
        usuario.setActivo(true);
        usuario.setRoles(new HashSet<>());
        usuarioRepository.save(usuario);

        asignarRolPorUsername(usuario.getUsername(), "SOLICITANTE");
    }

    @Transactional
    public Usuario asignarRolPorUsername(String username, String rolStr) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario no encontrado: " + username);
        }
        Optional<Rol> rolOpt = rolRepository.findByRol(rolStr);
        if (rolOpt.isEmpty()) {
            throw new IllegalStateException("Rol no encontrado: " + rolStr);
        }
        Usuario usuario = usuarioOpt.get();
        usuario.getRoles().add(rolOpt.get());
        return usuarioRepository.save(usuario);
    }
    @Transactional
    public void actualizarPerfil(String nombre, String telefono) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        Usuario usuario = getUsuarioActual();
        usuario.setNombre(nombre.trim());
        usuario.setTelefono(telefono == null || telefono.isBlank() ? null : telefono.trim());
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarIdioma(String idioma) {
        if (!"es".equals(idioma) && !"en".equals(idioma)) {
            throw new IllegalArgumentException("Idioma no válido.");
        }
        Usuario usuario = getUsuarioActual();
        usuario.setIdioma(idioma);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void cambiarPassword(String actual, String nueva, String confirmar) {
        Usuario usuario = getUsuarioActual();
        if (!passwordEncoder.matches(actual, usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual es incorrecta.");
        }
        if (nueva == null || nueva.length() < 8) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos ocho caracteres.");
        }
        if (!nueva.equals(confirmar)) {
            throw new IllegalArgumentException("Las contraseñas nuevas no coinciden.");
        }
        usuario.setPassword(passwordEncoder.encode(nueva));
        usuarioRepository.save(usuario);
    }
    
    @Transactional(readOnly = true)
    public String getRolActual() {
        Usuario usuario = getUsuarioActual();
        return usuario.getRoles().stream()
                .map(Rol::getRol)
                .findFirst()
                .orElse("");
    }
}
