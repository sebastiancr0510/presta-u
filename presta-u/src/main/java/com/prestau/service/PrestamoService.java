package com.prestau.service;

import com.prestau.domain.Prestamo;
import com.prestau.repository.PrestamoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrestamoService {
    private final PrestamoRepository prestamos;
    private final UsuarioService usuarioService;

    public PrestamoService(PrestamoRepository prestamos, UsuarioService usuarioService) {
        this.prestamos = prestamos;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<Prestamo> getPropios() {
        return prestamos.findBySolicitudUsuarioIdUsuarioOrderByEntregaDesc(usuarioService.getUsuarioActual().getIdUsuario());
    }
}
