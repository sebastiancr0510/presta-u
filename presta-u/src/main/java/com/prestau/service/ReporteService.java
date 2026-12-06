package com.prestau.service;

import com.prestau.domain.Bitacora;
import com.prestau.domain.ReportePeriodo;
import com.prestau.repository.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReporteService {
    private final SolicitudRepository solicitudes;
    private final PrestamoRepository prestamos;
    private final BitacoraRepository bitacora;

    public ReporteService(SolicitudRepository solicitudes, PrestamoRepository prestamos, BitacoraRepository bitacora) {
        this.solicitudes = solicitudes;
        this.prestamos = prestamos;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public ReportePeriodo porPeriodo(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        return new ReportePeriodo(solicitudes.buscarPeriodo(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay()),
                prestamos.buscarPeriodo(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay()));
    }

    @Transactional(readOnly = true)
    public List<Bitacora> consultarBitacora(LocalDate desde, LocalDate hasta, String accion, String texto) {
        validarPeriodo(desde, hasta);
        if (!accion.isEmpty() && !"REVISAR_SOLICITUD".equals(accion)
                && !"ENTREGAR_EQUIPO".equals(accion) && !"DEVOLVER_EQUIPO".equals(accion))
            throw new IllegalArgumentException("Acción de bitácora no válida.");
        return bitacora.buscar(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), accion, texto.trim());
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || hasta.isBefore(desde))
            throw new IllegalArgumentException("Indique un periodo válido: la fecha final no puede ser anterior a la inicial.");
        if (hasta.equals(LocalDate.MAX)) throw new IllegalArgumentException("La fecha final está fuera del rango permitido.");
    }
}
