package com.prestau.repository;

import com.prestau.domain.Equipo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Integer> {
    boolean existsByCategoriaIdCategoriaAndActivoTrue(Integer categoria);
    List<Equipo> findByActivoTrueAndEstadoOperativoOrderByNombreAsc(String estadoOperativo);
    boolean existsByCodigo(String codigo);

    List<Equipo> findByActivoTrueOrderByNombreAsc();
    
    @Query("SELECT e FROM Equipo e ORDER BY e.activo DESC, e.codigo ASC")
    List<Equipo> findTodosOrdenados();

    @Query("SELECT e FROM Equipo e WHERE e.activo = true AND (LOWER(e.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR LOWER(e.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))) ORDER BY e.nombre ASC")
    List<Equipo> consultaJPQL(@Param("texto") String texto);

    @Query("SELECT e FROM Equipo e WHERE e.activo = true AND e.categoria.idCategoria = :categoriaId AND (LOWER(e.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR LOWER(e.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))) ORDER BY e.nombre ASC")
    List<Equipo> consultaJPQLPorCategoria(@Param("texto") String texto, @Param("categoriaId") Integer categoriaId);
    @Query("SELECT e FROM Equipo e WHERE e.activo = true AND e.categoria.activa = true "
            + "AND e.estadoOperativo = :estado AND NOT EXISTS "
            + "(SELECT p.idPrestamo FROM Prestamo p WHERE p.solicitud.equipo = e AND p.devolucion IS NULL) "
            + "ORDER BY e.nombre ASC")
    List<Equipo> buscarDisponibles(@Param("estado") String estado);
}
