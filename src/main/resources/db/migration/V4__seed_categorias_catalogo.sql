INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Guitarras', 'guitarras', 'Guitarras y accesorios relacionados.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'guitarras' OR nombre = 'Guitarras'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Bajos', 'bajos', 'Bajos y accesorios relacionados.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'bajos' OR nombre = 'Bajos'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Ukeleles', 'ukeleles', 'Ukeleles y accesorios relacionados.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'ukeleles' OR nombre = 'Ukeleles'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Amplificadores', 'amplificadores', 'Amplificadores de instrumentos.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'amplificadores' OR nombre = 'Amplificadores'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Baterías', 'baterias', 'Baterías y percusión.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'baterias' OR nombre = 'Baterías'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Pianos y Teclados', 'pianos', 'Pianos y teclados musicales.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'pianos' OR nombre = 'Pianos y Teclados'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Vientos', 'vientos', 'Instrumentos de viento.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'vientos' OR nombre = 'Vientos'
);

INSERT INTO categoria (nombre, slug, descripcion, activo)
SELECT 'Estudio', 'estudio', 'Equipos y accesorios de estudio.', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM categoria WHERE slug = 'estudio' OR nombre = 'Estudio'
);
