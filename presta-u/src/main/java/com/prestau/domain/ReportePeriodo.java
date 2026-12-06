package com.prestau.domain;

import java.util.List;
import lombok.Getter;

@Getter
public class ReportePeriodo {
    private final List<Solicitud> solicitudes;
    private final List<Prestamo> prestamos;
    private int pendientes;
    private int aprobadas;
    private int rechazadas;
    private int canceladas;
    private int activos;
    private int atrasados;
    private int devueltos;

    public ReportePeriodo(List<Solicitud> solicitudes, List<Prestamo> prestamos) {
        this.solicitudes = solicitudes;
        this.prestamos = prestamos;
        for (Solicitud s : solicitudes) {
            if (s.getEstado() == EstadoSolicitud.PENDIENTE) pendientes++;
            else if (s.getEstado() == EstadoSolicitud.APROBADA) aprobadas++;
            else if (s.getEstado() == EstadoSolicitud.RECHAZADA) rechazadas++;
            else if (s.getEstado() == EstadoSolicitud.CANCELADA) canceladas++;
        }
        for (Prestamo p : prestamos) {
            if ("Devuelto".equals(p.getEstado())) devueltos++;
            else if ("Atrasado".equals(p.getEstado())) atrasados++;
            else activos++;
        }
    }
}
