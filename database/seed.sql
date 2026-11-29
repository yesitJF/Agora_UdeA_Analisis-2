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
     'application/pdf', 641),
    (2, '00000000-0000-0000-0000-000000000003', 4, 2, 'Resumen de estructuras',
     'Resumen para preparar el parcial.', 'resumen-estructuras.pdf',
     'application/pdf', 646);

INSERT INTO material_archivo (material_id, contenido) VALUES
    (1, decode('255044462d312e340a312030206f626a0a3c3c202f54797065202f436174616c6f67202f5061676573203220302052203e3e0a656e646f626a0a322030206f626a0a3c3c202f54797065202f5061676573202f436f756e742031202f4b696473205b33203020525d203e3e0a656e646f626a0a332030206f626a0a3c3c202f54797065202f50616765202f506172656e74203220302052202f4d65646961426f78205b30203020363132203739325d202f436f6e74656e7473203420302052202f5265736f7572636573203c3c202f466f6e74203c3c202f4631203520302052203e3e203e3e203e3e0a656e646f626a0a342030206f626a0a3c3c202f4c656e677468203937203e3e0a73747265616d0a4254202f463120313220546620343020373430205464202853514c3a2070726163746963612053454c4543542c2046524f4d207920574845524520736f62726520756e61207461626c6120646520657374756469616e7465732e2920546a2045540a656e6473747265616d0a656e646f626a0a352030206f626a0a3c3c202f54797065202f466f6e74202f53756274797065202f5479706531202f42617365466f6e74202f48656c766574696361203e3e0a656e646f626a0a787265660a3020360a303030303030303030302036353533352066200a30303030303030303039203030303030206e200a30303030303030303538203030303030206e200a30303030303030313135203030303030206e200a30303030303030323431203030303030206e200a30303030303030333838203030303030206e200a747261696c65720a3c3c202f53697a652036202f526f6f74203120302052203e3e0a7374617274787265660a3435380a2525454f460a', 'hex')),
    (2, decode('255044462d312e340a312030206f626a0a3c3c202f54797065202f436174616c6f67202f5061676573203220302052203e3e0a656e646f626a0a322030206f626a0a3c3c202f54797065202f5061676573202f436f756e742031202f4b696473205b33203020525d203e3e0a656e646f626a0a332030206f626a0a3c3c202f54797065202f50616765202f506172656e74203220302052202f4d65646961426f78205b30203020363132203739325d202f436f6e74656e7473203420302052202f5265736f7572636573203c3c202f466f6e74203c3c202f4631203520302052203e3e203e3e203e3e0a656e646f626a0a342030206f626a0a3c3c202f4c656e67746820313031203e3e0a73747265616d0a4254202f463120313220546620343020373430205464202845737472756374757261733a206964656e7469666963612061706f796f732c206361726761732079207265616363696f6e657320616e7465732064656c2063616c63756c6f2e2920546a2045540a656e6473747265616d0a656e646f626a0a352030206f626a0a3c3c202f54797065202f466f6e74202f53756274797065202f5479706531202f42617365466f6e74202f48656c766574696361203e3e0a656e646f626a0a787265660a3020360a303030303030303030302036353533352066200a30303030303030303039203030303030206e200a30303030303030303538203030303030206e200a30303030303030313135203030303030206e200a30303030303030323431203030303030206e200a30303030303030333933203030303030206e200a747261696c65720a3c3c202f53697a652036202f526f6f74203120302052203e3e0a7374617274787265660a3436330a2525454f460a', 'hex'));

SELECT setval('programa_academico_id_seq', 6);
SELECT setval('asignatura_id_seq', 18);
SELECT setval('categoria_id_seq', 5);
SELECT setval('publicacion_id_seq', 2);
SELECT setval('comentario_id_seq', 2);
SELECT setval('comunidad_id_seq', 2);
SELECT setval('material_academico_id_seq', 2);
