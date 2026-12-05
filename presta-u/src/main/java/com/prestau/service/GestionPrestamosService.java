package com.prestau.service;

import com.prestau.domain.*;
import com.prestau.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestionPrestamosService {
    private final SolicitudRepository solicitudes;
    private final PrestamoRepository prestamos;
    private final BitacoraRepository bitacora;
    private final UsuarioService usuarios;

    public GestionPrestamosService(SolicitudRepository solicitudes, PrestamoRepository prestamos,
            BitacoraRepository bitacora, UsuarioService usuarios) {
        this.solicitudes = solicitudes;
        this.prestamos = prestamos;
        this.bitacora = bitacora;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<Solicitud> recibidas(String estado, String texto) {
        return solicitudes.buscarRecibidas(estadoSolicitud(estado), texto.trim());
    }

    @Transactional(readOnly = true)
    public Solicitud getSolicitud(Integer id) {
        var resultado = solicitudes.findById(id);
        if (resultado.isEmpty()) throw new IllegalArgumentException("La solicitud no existe.");
        return resultado.get();
    }

    @Transactional(readOnly = true)
    public Prestamo getPrestamoSolicitud(Integer id) {
        var resultado = prestamos.findBySolicitudIdSolicitud(id);
        if (resultado.isEmpty()) return null;
        return resultado.get();
    }

    @Transactional
    public void revisar(Integer id, String decision, String observacion) {
        Usuario encargado = usuarios.getUsuarioActual();
        Solicitud solicitud = getSolicitud(id);
        if (solicitud.getEstado() != EstadoSolicitud.PENDIENTE)
            throw new IllegalArgumentException("Solo se revisan solicitudes pendientes.");
        if (!"APROBADA".equals(decision) && !"RECHAZADA".equals(decision))
            throw new IllegalArgumentException("Seleccione aprobar o rechazar.");
        String nota = validarNota(observacion);
        if ("RECHAZADA".equals(decision) && nota.isEmpty())
            throw new IllegalArgumentException("Indique el motivo del rechazo.");
        if ("APROBADA".equals(decision)) {
            validarEquipo(solicitud.getEquipo());
            if (!solicitud.getInicio().isAfter(LocalDateTime.now().withNano(0)))
                throw new IllegalArgumentException("No se puede aprobar una solicitud cuyo retiro ya pasó.");
            if (solicitudes.contarSuperpuestas(solicitud.getEquipo().getIdEquipo(), EstadoSolicitud.APROBADA,
                    solicitud.getInicio(), solicitud.getFin()) > 0)
                throw new IllegalArgumentException("El equipo ya tiene una reserva aprobada en ese periodo.");
            if (prestamos.existsBySolicitudEquipoIdEquipoAndDevolucionIsNull(solicitud.getEquipo().getIdEquipo()))
                throw new IllegalArgumentException("El equipo tiene un préstamo sin devolver.");
        }
        solicitud.setEstado(EstadoSolicitud.valueOf(decision));
        solicitud.setObservacion(nota);
        solicitudes.save(solicitud);
        registrar(encargado, solicitud, null, "REVISAR_SOLICITUD", "PENDIENTE", decision,
                nota.isEmpty() ? "Solicitud aprobada." : nota);
    }

    @Transactional
    public Prestamo entregar(Integer id, String observacion) {
        Usuario encargado = usuarios.getUsuarioActual();
        Solicitud solicitud = getSolicitud(id);
        if (solicitud.getEstado() != EstadoSolicitud.APROBADA)
            throw new IllegalArgumentException("Solo se puede entregar una solicitud aprobada.");
        if (prestamos.findBySolicitudIdSolicitud(id).isPresent())
            throw new IllegalArgumentException("Esta solicitud ya tiene un préstamo registrado.");
        validarEquipo(solicitud.getEquipo());
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        if (ahora.isBefore(solicitud.getInicio()) || !ahora.isBefore(solicitud.getFin()))
            throw new IllegalArgumentException("La entrega debe realizarse dentro del periodo aprobado.");
        if (prestamos.existsBySolicitudEquipoIdEquipoAndDevolucionIsNull(solicitud.getEquipo().getIdEquipo()))
            throw new IllegalArgumentException("El equipo tiene otro préstamo sin devolver.");
        String nota = validarNota(observacion);
        Prestamo prestamo = new Prestamo();
        prestamo.setSolicitud(solicitud);
        prestamo.setEntrega(ahora);
        prestamo.setVencimiento(solicitud.getFin());
        prestamos.save(prestamo);
        registrar(encargado, solicitud, prestamo, "ENTREGAR_EQUIPO", "RESERVADO", "Activo",
                nota.isEmpty() ? "Entrega registrada; equipo ocupado por este préstamo." : nota);
        return prestamo;
    }

    @Transactional
    public void devolver(Integer id, String observacion) {
        Usuario encargado = usuarios.getUsuarioActual();
        var resultado = prestamos.findById(id);
        if (resultado.isEmpty()) throw new IllegalArgumentException("El préstamo no existe.");
        Prestamo prestamo = resultado.get();
        if (prestamo.getDevolucion() != null)
            throw new IllegalArgumentException("El préstamo ya fue devuelto.");
        String nota = validarNota(observacion);
        String anterior = prestamo.getEstado();
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        if (ahora.isBefore(prestamo.getEntrega()))
            throw new IllegalArgumentException("La devolución no puede ser anterior a la entrega.");
        prestamo.setDevolucion(ahora);
        prestamos.save(prestamo);
        registrar(encargado, prestamo.getSolicitud(), prestamo, "DEVOLVER_EQUIPO", anterior, "Devuelto",
                nota.isEmpty() ? "Devolución registrada; finaliza la ocupación por este préstamo." : nota);
    }

    @Transactional(readOnly = true)
    public List<Prestamo> buscarPrestamos(String estado, String texto) {
        if (!estado.isEmpty() && !"Activo".equals(estado) && !"Atrasado".equals(estado) && !"Devuelto".equals(estado))
            throw new IllegalArgumentException("Estado de préstamo no válido.");
        return prestamos.buscarGestion(estado, texto.trim(), LocalDateTime.now().withNano(0));
    }

    private void registrar(Usuario usuario, Solicitud solicitud, Prestamo prestamo,
            String accion, String anterior, String nuevo, String detalle) {
        Bitacora registro = new Bitacora();
        registro.setUsuario(usuario);
        registro.setSolicitud(solicitud);
        registro.setPrestamo(prestamo);
        registro.setFecha(LocalDateTime.now().withNano(0));
        registro.setAccion(accion);
        registro.setEstadoAnterior(anterior);
        registro.setEstadoNuevo(nuevo);
        registro.setDetalle(detalle);
        bitacora.save(registro);
    }

    private void validarEquipo(Equipo equipo) {
        if (!Boolean.TRUE.equals(equipo.getActivo()) || !Boolean.TRUE.equals(equipo.getCategoria().getActiva())
                || !EquipoService.EN_SERVICIO.equals(equipo.getEstadoOperativo()))
            throw new IllegalArgumentException("El equipo está inactivo, en mantenimiento o su categoría está inactiva.");
    }

    private String validarNota(String observacion) {
        String nota = observacion == null ? "" : observacion.trim();
        if (nota.length() > 300) throw new IllegalArgumentException("La observación admite hasta 300 caracteres.");
        return nota;
    }

    private EstadoSolicitud estadoSolicitud(String estado) {
        if (estado.isEmpty()) return null;
        try { return EstadoSolicitud.valueOf(estado); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Estado de solicitud no válido."); }
    }
}
