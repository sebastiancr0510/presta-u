package com.prestau.repository;

import com.prestau.domain.Prestamo;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, Integer> {
    boolean existsBySolicitudEquipoIdEquipoAndDevolucionIsNull(Integer equipo);
    List<Prestamo> findBySolicitudUsuarioIdUsuarioOrderByEntregaDesc(Integer usuario);
    Optional<Prestamo> findBySolicitudIdSolicitud(Integer solicitud);

    @Query("SELECT p FROM Prestamo p WHERE "
            + "(:estado = '' OR (:estado = 'Devuelto' AND p.devolucion IS NOT NULL) "
            + "OR (:estado = 'Activo' AND p.devolucion IS NULL AND p.vencimiento >= :ahora) "
            + "OR (:estado = 'Atrasado' AND p.devolucion IS NULL AND p.vencimiento < :ahora)) "
            + "AND (LOWER(p.solicitud.usuario.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(p.solicitud.usuario.username) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(p.solicitud.equipo.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(p.solicitud.equipo.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "ORDER BY p.entrega DESC, p.idPrestamo DESC")
    List<Prestamo> buscarGestion(@Param("estado") String estado, @Param("texto") String texto,
            @Param("ahora") LocalDateTime ahora);

    @Query("SELECT p FROM Prestamo p WHERE p.entrega >= :desde AND p.entrega < :hasta ORDER BY p.entrega DESC")
    List<Prestamo> buscarPeriodo(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
