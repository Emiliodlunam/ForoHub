package com.forohub.dto.respuesta;

import com.forohub.model.Respuesta;

import java.time.LocalDateTime;

public record RespuestaResponse(
        Long id,
        String mensaje,
        LocalDateTime fecha,
        Boolean solucion,
        String autorNombre,
        String autorEmail
) {
    public static RespuestaResponse from(Respuesta r) {
        return new RespuestaResponse(
                r.getId(),
                r.getMensaje(),
                r.getFecha(),
                r.getSolucion(),
                r.getAutor().getNombre(),
                r.getAutor().getEmail()
        );
    }
}
