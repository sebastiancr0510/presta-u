package com.prestau.repository;

import com.prestau.domain.Solicitud;
import com.prestau.domain.EstadoSolicitud;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SolicitudRepository extends JpaRepository<Solicitud, Integer> {
    List<Solicitud> findByUsuarioIdUsuarioOrderByCreadaDesc(Integer usuario);
    Optional<Solicitud> findByIdSolicitudAndUsuarioIdUsuario(Integer id, Integer usuario);

    @Query("SELECT COUNT(s) FROM Solicitud s WHERE s.equipo.idEquipo = :equipo AND s.estado = :estado AND s.inicio < :fin AND s.fin > :inicio")
    long contarSuperpuestas(@Param("equipo") Integer equipo, @Param("estado") EstadoSolicitud estado,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    boolean existsByUsuarioIdUsuarioAndEquipoIdEquipoAndInicioAndFinAndEstado(
            Integer usuario, Integer equipo, LocalDateTime inicio, LocalDateTime fin, EstadoSolicitud estado);

    @Query("SELECT s FROM Solicitud s WHERE (:estado IS NULL OR s.estado = :estado) "
            + "AND (LOWER(s.usuario.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(s.usuario.username) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(s.equipo.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(s.equipo.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(s.motivo) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "ORDER BY s.creada DESC, s.idSolicitud DESC")
    List<Solicitud> buscarRecibidas(@Param("estado") EstadoSolicitud estado, @Param("texto") String texto);

    @Query("SELECT s FROM Solicitud s WHERE s.creada >= :desde AND s.creada < :hasta ORDER BY s.creada DESC")
    List<Solicitud> buscarPeriodo(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
