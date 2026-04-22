CREATE TABLE respuestas (
    id          BIGSERIAL PRIMARY KEY,
    mensaje     TEXT      NOT NULL,
    topico_id   BIGINT    NOT NULL REFERENCES topicos(id),
    autor_id    BIGINT    NOT NULL REFERENCES usuarios(id),
    fecha       TIMESTAMP NOT NULL DEFAULT NOW(),
    solucion    BOOLEAN   NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_respuestas_topico ON respuestas(topico_id);
