package com.prestau.repository;

import com.prestau.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    public Optional<Usuario> findByUsernameAndActivoTrue(String username);

    public Optional<Usuario> findByUsername(String username);

    public boolean existsByUsername(String username);

    public boolean existsByCorreo(String correo);

    public boolean existsByIdentificacion(String identificacion);    
}
