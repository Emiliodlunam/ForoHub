package com.forohub.dto.topico;

import com.forohub.model.EstadoTopico;
import com.forohub.model.Topico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// ── Request: crear tópico ────────────────────────────────────────────────────
public record CrearTopicoRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(min = 5, max = 200, message = "El título debe tener entre 5 y 200 caracteres")
        String titulo,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(min = 10, message = "El mensaje debe tener al menos 10 caracteres")
        String mensaje,

        @NotBlank(message = "El curso es obligatorio")
        String curso
) {}
