CREATE TABLE topicos (
    id          BIGSERIAL PRIMARY KEY,
    titulo      VARCHAR(200)  NOT NULL,
    mensaje     TEXT          NOT NULL,
    fecha       TIMESTAMP     NOT NULL DEFAULT NOW(),
    estado      VARCHAR(20)   NOT NULL DEFAULT 'ABIERTO',
    autor_id    BIGINT        NOT NULL REFERENCES usuarios(id),
    curso       VARCHAR(100)  NOT NULL,
    activo      BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_topicos_estado  ON topicos(estado);
CREATE INDEX idx_topicos_autor   ON topicos(autor_id);
CREATE INDEX idx_topicos_curso   ON topicos(curso);
