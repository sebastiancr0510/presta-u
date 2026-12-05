package com.prestau.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "bitacora")
public class Bitacora {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bitacora")
    private Integer idBitacora;
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_solicitud")
    private Solicitud solicitud;
    @ManyToOne
    @JoinColumn(name = "id_prestamo")
    private Prestamo prestamo;
    @Column(nullable = false)
    private LocalDateTime fecha;
    @Column(nullable = false, length = 30)
    private String accion;
    @Column(name = "estado_anterior", nullable = false, length = 20)
    private String estadoAnterior;
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private String estadoNuevo;
    @Column(nullable = false, length = 300)
    private String detalle;
}
