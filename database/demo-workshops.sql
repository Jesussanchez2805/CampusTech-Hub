-- Datos de demostración para CampusTech Hub (PostgreSQL).
-- Ejecutar después de schema.sql. Solo agrega talleres; no crea usuarios.
-- Las fechas se calculan desde el momento de ejecución para conservarse futuras.

WITH sample_workshops (title, description, mentor_name, category, event_offset, max_capacity) AS (
    VALUES
        (
            'Construye APIs REST con Spring Boot',
            'Diseña una API desde cero, organiza controladores y servicios, valida datos con Bean Validation y documenta tus rutas con OpenAPI.',
            'Laura Méndez',
            'Spring Boot',
            INTERVAL '4 days',
            24
        ),
        (
            'SQL práctico para analizar datos',
            'Resuelve consultas con JOIN, agregaciones y subconsultas usando un caso práctico de información académica.',
            'Andrés Rojas',
            'Bases de Datos',
            INTERVAL '7 days',
            28
        ),
        (
            'Interfaces web con JavaScript',
            'Crea una experiencia accesible y adaptable a móviles; conecta formularios con una API usando fetch y estados claros.',
            'Camila Torres',
            'Frontend',
            INTERVAL '10 days',
            20
        ),
        (
            'Git y GitHub para trabajar en equipo',
            'Practica ramas, commits pequeños, resolución de conflictos y Pull Requests en un flujo colaborativo.',
            'Mateo Castillo',
            'Herramientas de desarrollo',
            INTERVAL '13 days',
            30
        ),
        (
            'Primeros pasos con Docker',
            'Empaqueta una aplicación, configura variables de entorno y ejecuta servicios locales con contenedores.',
            'Sofía Herrera',
            'DevOps',
            INTERVAL '17 days',
            18
        ),
        (
            'Seguridad básica para aplicaciones web',
            'Aprende a reconocer riesgos comunes y aplicar buenas prácticas para validar entradas, proteger sesiones y cuidar credenciales.',
            'Daniela Pardo',
            'Ciberseguridad',
            INTERVAL '21 days',
            22
        )
)
INSERT INTO workshops (
    title, description, mentor_name, category, event_date_time, max_capacity, status
)
SELECT
    sample.title,
    sample.description,
    sample.mentor_name,
    sample.category,
    LOCALTIMESTAMP + sample.event_offset,
    sample.max_capacity,
    'PROGRAMADO'
FROM sample_workshops AS sample
WHERE NOT EXISTS (
    SELECT 1
    FROM workshops AS existing
    WHERE LOWER(existing.title) = LOWER(sample.title)
);
