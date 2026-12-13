-- datos de prueba, solo se cargan con H2 (perfil local y tests). Clave de los usuarios: 1234
INSERT INTO usuarios (email, password, nombre, apellido, telefono, direccion, rol) VALUES
('cliente@petsalud.cl', '$2a$10$9cQeN7Rw/vXzQkbfrHPGJePTD1xUK/kd2i0vn7qIzYE74nBNptF2G', 'Matias', 'Soto', '+56911111111', 'Av. Principal 123', 'CLIENTE'),
('vet@petsalud.cl', '$2a$10$9cQeN7Rw/vXzQkbfrHPGJePTD1xUK/kd2i0vn7qIzYE74nBNptF2G', 'Camila', 'Rojas', '+56922222222', 'Clinica PETSALUD', 'VETERINARIO'),
('admin@petsalud.cl', '$2a$10$9cQeN7Rw/vXzQkbfrHPGJePTD1xUK/kd2i0vn7qIzYE74nBNptF2G', 'Admin', 'PetSalud', '+56933333333', 'Clinica PETSALUD', 'ADMIN');

INSERT INTO mascotas (nombre, especie, raza, fecha_nacimiento, sexo, usuario_id) VALUES
('Rocky', 'Perro', 'Labrador', '2021-03-15', 'Macho', 1),
('Luna', 'Gato', 'Siames', '2022-07-02', 'Hembra', 1);

INSERT INTO citas (fecha_hora, estado, motivo, mascota_id, veterinario_id) VALUES
('2026-12-20 10:30:00', 'Agendada', 'Control anual y vacunas', 1, 2),
('2026-12-22 16:00:00', 'Agendada', 'Revision dental', 2, 2);

INSERT INTO expedientes_medicos (fecha, descripcion, diagnostico, tratamiento, mascota_id, veterinario_id) VALUES
('2026-12-10 11:15:00', 'Consulta por perdida de apetito', 'Gastritis leve', 'Dieta blanda por 5 dias y omeprazol', 1, 2);

INSERT INTO productos (nombre, descripcion, precio, stock, categoria) VALUES
('Alimento Premium Perro 3kg', 'Alimento seco para perros adultos', 18990.00, 25, 'Alimentos'),
('Antiparasitario Pipeta', 'Pipeta para perros de 10 a 25 kg', 11990.00, 40, 'Farmacia'),
('Arena Sanitaria 10kg', 'Arena aglomerante para gatos', 8990.00, 6, 'Higiene');

INSERT INTO ventas (fecha, total, usuario_id) VALUES ('2026-12-13 16:00:00', 30980.00, 1);
INSERT INTO venta_productos (venta_id, producto_id) VALUES (1, 1), (1, 2);

INSERT INTO recompensas (puntos, descripcion, fecha, usuario_id) VALUES
(310, 'Puntos por compra #1', '2026-12-13 16:00:00', 1);
