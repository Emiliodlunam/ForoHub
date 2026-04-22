package com.forohub.repository;

import com.forohub.model.Respuesta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    Page<Respuesta> findByTopicoIdOrderByFechaAsc(Long topicoId, Pageable pageable);
    long countByTopicoId(Long topicoId);
}
