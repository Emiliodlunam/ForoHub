package com.forohub.dto.respuesta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearRespuestaRequest(
        @NotBlank(message = "El mensaje es obligatorio")
        @Size(min = 5, message = "La respuesta debe tener al menos 5 caracteres")
        String mensaje
) {}
