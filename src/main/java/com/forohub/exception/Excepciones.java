package com.forohub.exception;

// ── Excepciones de dominio ────────────────────────────────────────────────────

class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con id " + id + " no encontrado");
    }
}

class TopicoNoEncontradoException extends RecursoNoEncontradoException {
    public TopicoNoEncontradoException(Long id) {
        super("Tópico", id);
    }
}

class RespuestaNoEncontradaException extends RecursoNoEncontradoException {
    public RespuestaNoEncontradaException(Long id) {
        super("Respuesta", id);
    }
}

class UsuarioNoEncontradoException extends RecursoNoEncontradoException {
    public UsuarioNoEncontradoException(Long id) {
        super("Usuario", id);
    }
}

class TopicoYaExisteException extends RuntimeException {
    public TopicoYaExisteException() {
        super("Ya existe un tópico con el mismo título y mensaje");
    }
}

class EmailYaRegistradoException extends RuntimeException {
    public EmailYaRegistradoException(String email) {
        super("El email " + email + " ya está registrado");
    }
}

class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException() {
        super("No tienes permisos para realizar esta acción");
    }
}
