package com.prestau.repository;

import com.prestau.domain.Bitacora;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BitacoraRepository extends JpaRepository<Bitacora, Integer> {
    @Query("SELECT b FROM Bitacora b WHERE b.fecha >= :desde AND b.fecha < :hasta "
            + "AND (:accion = '' OR b.accion = :accion) "
            + "AND (LOWER(b.usuario.username) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(b.detalle) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(b.solicitud.equipo.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "ORDER BY b.fecha DESC, b.idBitacora DESC")
    List<Bitacora> buscar(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
            @Param("accion") String accion, @Param("texto") String texto);
}
