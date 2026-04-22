package com.forohub.repository;

import com.forohub.model.EstadoTopico;
import com.forohub.model.Topico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    Page<Topico> findByActivoTrueOrderByFechaDesc(Pageable pageable);

    @Query("SELECT t FROM Topico t WHERE t.activo = true " +
           "AND (:curso IS NULL OR t.curso = :curso) " +
           "AND (:estado IS NULL OR t.estado = :estado) " +
           "ORDER BY t.fecha DESC")
    Page<Topico> buscarConFiltros(
            @Param("curso")  String curso,
            @Param("estado") EstadoTopico estado,
            Pageable pageable);

    boolean existsByTituloAndMensaje(String titulo, String mensaje);
}
