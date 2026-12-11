-- Pase de lista: un registro por alumno, por grupo y por día.
-- estado: 1 = ASISTENCIA, 2 = FALTA, 3 = JUSTIFICADA.
-- id_grupo se guarda en la fila (no se deduce de estudiante.id_grupo) para que el historial del
-- grupo no cambie si después el alumno se reasigna a otro grupo.
-- id_usuario / fecha_hora_registro: quién guardó el pase por última vez y cuándo (hora de México).
CREATE TABLE asistencia (
    id_asistencia        INT AUTO_INCREMENT PRIMARY KEY,
    id_grupo             INT       NOT NULL,
    id_estudiante        INT       NOT NULL,
    fecha                DATE      NOT NULL,
    estado               SMALLINT  NOT NULL,
    id_usuario           INT       NOT NULL,
    fecha_hora_registro  DATETIME  NOT NULL,
    CONSTRAINT uq_asistencia_grupo_estudiante_fecha UNIQUE (id_grupo, id_estudiante, fecha),
    CONSTRAINT fk_asistencia_grupo FOREIGN KEY (id_grupo) REFERENCES grupo (id_grupo) ON DELETE CASCADE,
    CONSTRAINT fk_asistencia_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante (id_estudiante) ON DELETE CASCADE,
    CONSTRAINT fk_asistencia_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_asistencia_grupo_fecha ON asistencia (id_grupo, fecha);
