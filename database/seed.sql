-- Datos de prueba. Contraseña para todos los usuarios: password
-- Hash BCrypt real generado con costo 10.
INSERT INTO programa_academico (id, nombre) VALUES
    (1, 'Ingeniería de Sistemas'),
    (2, 'Ingeniería Civil'),
    (3, 'Medicina'),
    (4, 'Derecho'),
    (5, 'Psicología'),
    (6, 'Administración de Empresas');

INSERT INTO asignatura (id, nombre, programa_id) VALUES
    (1, 'Estructuras de Datos', 1), (2, 'Bases de Datos', 1), (3, 'Ingeniería de Software', 1),
    (4, 'Resistencia de Materiales', 2), (5, 'Hidráulica', 2), (6, 'Topografía', 2),
    (7, 'Anatomía', 3), (8, 'Fisiología', 3), (9, 'Bioquímica', 3),
    (10, 'Derecho Constitucional', 4), (11, 'Obligaciones', 4), (12, 'Derecho Penal', 4),
    (13, 'Psicología del Desarrollo', 5), (14, 'Psicología Social', 5), (15, 'Neuropsicología', 5),
    (16, 'Contabilidad', 6), (17, 'Mercadeo', 6), (18, 'Gestión Humana', 6);

INSERT INTO categoria (id, nombre) VALUES
    (1, 'General'), (2, 'Académico'), (3, 'Anuncio'), (4, 'Proyecto'), (5, 'Producto o servicio');

INSERT INTO usuario (id, nombre, correo, contrasena_hash, programa_id, tipo) VALUES
    ('00000000-0000-0000-0000-000000000001', 'Administrador Ágora', 'admin@udea.edu.co',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 'ADMINISTRADOR'),
    ('00000000-0000-0000-0000-000000000002', 'Laura Gómez', 'laura.gomez@udea.edu.co',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 'ESTUDIANTE'),
    ('00000000-0000-0000-0000-000000000003', 'Camila Restrepo', 'camila.restrepo@udea.edu.co',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, 'ESTUDIANTE'),
    ('00000000-0000-0000-0000-000000000004', 'Andrés Ramírez', 'andres.ramirez@udea.edu.co',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, 'ESTUDIANTE'),
    ('00000000-0000-0000-0000-000000000005', 'Santiago Arango', 'santiago.arango@udea.edu.co',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, 'ESTUDIANTE');

INSERT INTO perfil (usuario_id, semestre, descripcion) VALUES
    ('00000000-0000-0000-0000-000000000002', 5, 'Me interesa construir tecnología para la educación.'),
    ('00000000-0000-0000-0000-000000000003', 6, 'Aprendiendo a diseñar espacios sostenibles.'),
    ('00000000-0000-0000-0000-000000000004', 4, 'Apasionado por la investigación y la salud.'),
    ('00000000-0000-0000-0000-000000000005', 7, 'Estudiante y lector de historia.');

INSERT INTO perfil_interes (usuario_id, interes) VALUES
    ('00000000-0000-0000-0000-000000000002', 'Programación'),
    ('00000000-0000-0000-0000-000000000002', 'Educación'),
    ('00000000-0000-0000-0000-000000000003', 'Diseño'),
    ('00000000-0000-0000-0000-000000000004', 'Investigación'),
    ('00000000-0000-0000-0000-000000000005', 'Historia');

INSERT INTO publicacion (id, autor_id, categoria_id, titulo, contenido) VALUES
    (1, '00000000-0000-0000-0000-000000000002', 2, 'Grupo de estudio de bases de datos',
     'Busco compañeros para repasar consultas SQL antes del parcial.'),
    (2, '00000000-0000-0000-0000-000000000003', 1, 'Recomendaciones para la biblioteca',
     '¿Qué espacios tranquilos recomiendan para estudiar en Ciudad Universitaria?');

INSERT INTO comentario (publicacion_id, autor_id, contenido) VALUES
    (1, '00000000-0000-0000-0000-000000000004', 'Me interesa participar en el grupo.'),
    (1, '00000000-0000-0000-0000-000000000005', 'También puedo compartir apuntes.');

INSERT INTO comunidad (id, nombre, descripcion, tipo) VALUES
    (1, 'Ingeniería de Sistemas UdeA', 'Espacio para compartir noticias y proyectos de la carrera.', 'Carrera'),
    (2, 'Club de proyectos', 'Personas interesadas en crear proyectos interdisciplinarios.', 'Proyecto');

INSERT INTO membresia (comunidad_id, usuario_id) VALUES
    (1, '00000000-0000-0000-0000-000000000002'),
    (1, '00000000-0000-0000-0000-000000000003'),
    (2, '00000000-0000-0000-0000-000000000002'),
    (2, '00000000-0000-0000-0000-000000000004');

INSERT INTO material_academico
    (id, autor_id, asignatura_id, programa_id, titulo, descripcion,
     nombre_archivo, tipo_archivo, tamano_bytes)
VALUES
    (1, '00000000-0000-0000-0000-000000000002', 2, 1, 'Guía de SQL',
     'Ejercicios introductorios de consultas.', 'guia-sql.pdf',
     'application/pdf', 12),
    (2, '00000000-0000-0000-0000-000000000003', 4, 2, 'Resumen de estructuras',
     'Resumen para preparar el parcial.', 'resumen-estructuras.pdf',
     'application/pdf', 12);

INSERT INTO material_archivo (material_id, contenido) VALUES
    (1, decode('255044462D312E34', 'hex')),
    (2, decode('255044462D312E34', 'hex'));

SELECT setval('programa_academico_id_seq', 6);
SELECT setval('asignatura_id_seq', 18);
SELECT setval('categoria_id_seq', 5);
SELECT setval('publicacion_id_seq', 2);
SELECT setval('comentario_id_seq', 2);
SELECT setval('comunidad_id_seq', 2);
SELECT setval('material_academico_id_seq', 2);
