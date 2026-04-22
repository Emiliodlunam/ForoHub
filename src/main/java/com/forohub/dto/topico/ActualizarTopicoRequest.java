package com.forohub.dto.topico;

import jakarta.validation.constraints.Size;

public record ActualizarTopicoRequest(
        @Size(min = 5, max = 200)
        String titulo,

        @Size(min = 10)
        String mensaje,

        String curso
) {}
