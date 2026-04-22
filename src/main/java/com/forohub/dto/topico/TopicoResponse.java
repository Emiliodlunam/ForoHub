package com.forohub.dto.topico;

import com.forohub.model.EstadoTopico;
import com.forohub.model.Topico;

import java.time.LocalDateTime;

public record TopicoResponse(
        Long id,
        String titulo,
        String mensaje,
        LocalDateTime fecha,
        EstadoTopico estado,
        String curso,
        String autorNombre,
        String autorEmail,
        int totalRespuestas
) {
    public static TopicoResponse from(Topico t) {
        return new TopicoResponse(
                t.getId(),
                t.getTitulo(),
                t.getMensaje(),
                t.getFecha(),
                t.getEstado(),
                t.getCurso(),
                t.getAutor().getNombre(),
                t.getAutor().getEmail(),
                t.getRespuestas().size()
        );
    }
}
