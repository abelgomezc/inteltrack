-- =====================================================
-- V7: DATOS SEMILLA
-- Sistema IntelTrack - Plataforma OSINT
-- TODOS LOS DATOS SON COMPLETAMENTE FICTICIOS
-- Solo para demostracion tecnica y academica
-- =====================================================

-- =====================================================
-- USUARIOS DEL SISTEMA
-- Passwords: Admin123!, Super123!, Analista123!
-- Hash BCrypt generado con strength 10
-- =====================================================
INSERT INTO usuarios (nombre_usuario, nombre_completo, correo, contrasena_hash, rol, es_activo) VALUES
-- Password: Admin123!
('admin', 'Abel Sebastian Gomez', 'admin@inteltrack.local', '$2a$10$HN12aXYFo4q1Zce/TYdnwOpXhoM0xsyM2tfyRCMG0Hck6Ag7rVPHK', 'ADMINISTRADOR', TRUE),
-- Password: Super123!
('supervisor', 'Abel Gomez', 'supervisor@inteltrack.local', '$2a$10$X/A0cH.ZR.tsRCDMmN429.fIhEujCr7g3zhXz.uA11wXPFHDeS08u', 'SUPERVISOR', TRUE),
-- Password: Analista123!
('analista', 'Abel Gomez', 'analista@inteltrack.local', '$2a$10$CVPINhjvgAanWiyqddfYbeyTWPjLlfr2XT7aur.gyStm942hsDUTe', 'ANALISTA', TRUE);

-- =====================================================
-- 50 PERSONAS FICTICIAS
-- Mezcla de niveles de riesgo y perfiles
-- =====================================================
INSERT INTO personas (nombres, apellidos, alias, cedula, fecha_nacimiento, nacionalidad, genero, direccion, ciudad, telefono, correo, ocupacion, nivel_riesgo, puntuacion_riesgo, tiene_antecedentes, es_buscado) VALUES
-- NIVEL CRITICO (10 personas) - Red de narcotrafico
('Roberto Carlos', 'Villacis Andrade', 'El Patron, RC', '1701234567', '1975-03-15', 'Ecuatoriana', 'MASCULINO', 'Av. Amazonas N34-123', 'Quito', '0991234567', 'rc_villacis@mail.com', 'Empresario', 'CRITICO', 92, TRUE, TRUE),
('Miguel Angel', 'Zambrano Moreira', 'El Tigre', '0912345678', '1980-07-22', 'Ecuatoriana', 'MASCULINO', 'Km 5.5 Via a Daule', 'Guayaquil', '0987654321', NULL, 'Comerciante', 'CRITICO', 88, TRUE, TRUE),
('Pedro Luis', 'Intriago Delgado', 'El Contador', '1312345678', '1972-11-30', 'Ecuatoriana', 'MASCULINO', 'Calle Rocafuerte 456', 'Manta', '0998765432', 'pl_intriago@mail.com', 'Contador', 'CRITICO', 85, TRUE, FALSE),
('Carlos Andres', 'Velez Macias', 'Carlitos', '0812345678', '1985-04-18', 'Ecuatoriana', 'MASCULINO', 'Av. Principal S/N', 'Esmeraldas', '0976543210', NULL, 'Pescador', 'CRITICO', 90, TRUE, TRUE),
('Fernando Jose', 'Alcivar Bravo', 'El Flaco', '2312345678', '1978-09-05', 'Ecuatoriana', 'MASCULINO', 'Ciudadela Las Palmas', 'Santo Domingo', '0965432109', NULL, 'Transportista', 'CRITICO', 87, TRUE, TRUE),
('Luis Alberto', 'Cevallos Ponce', 'El Chino', '0712345678', '1982-01-20', 'Ecuatoriana', 'MASCULINO', 'Barrio Sur', 'Machala', '0954321098', 'lcevallos@mail.com', 'Agricultor', 'CRITICO', 83, TRUE, FALSE),
('Jorge Eduardo', 'Murillo Castro', 'El Gordo', '1712345670', '1970-06-12', 'Ecuatoriana', 'MASCULINO', 'Sector La Y', 'Quito', '0943210987', NULL, 'Importador', 'CRITICO', 91, TRUE, TRUE),
('Diana Patricia', 'Loor Mendoza', 'La Jefa', '1312345670', '1979-12-08', 'Ecuatoriana', 'FEMENINO', 'Urbanizacion Los Ceibos', 'Guayaquil', '0932109876', 'd.loor@mail.com', 'Empresaria', 'CRITICO', 86, TRUE, FALSE),
('Victor Manuel', 'Espinoza Reyes', 'El Doctor', '0912345670', '1968-02-28', 'Ecuatoriana', 'MASCULINO', 'Av. Francisco de Orellana', 'Guayaquil', '0921098765', 'vespinoza@mail.com', 'Medico', 'CRITICO', 79, TRUE, TRUE),
('Ramon Alberto', 'Quiroz Salazar', 'El Viejo', '0612345678', '1960-08-14', 'Ecuatoriana', 'MASCULINO', 'Sector Rural', 'Babahoyo', '0910987654', NULL, 'Ganadero', 'CRITICO', 84, TRUE, FALSE),

-- NIVEL ALTO (15 personas) - Asociados y operadores
('Marco Antonio', 'Parrales Velez', 'Tony', '1712345671', '1988-05-25', 'Ecuatoriana', 'MASCULINO', 'Calle 10 de Agosto', 'Quito', '0998123456', 'mparrales@mail.com', 'Chofer', 'ALTO', 68, TRUE, FALSE),
('Sandra Lucia', 'Briones Garcia', 'La Negra', '0912345671', '1990-03-17', 'Ecuatoriana', 'FEMENINO', 'Sauces 8', 'Guayaquil', '0987123456', NULL, 'Ama de casa', 'ALTO', 62, FALSE, FALSE),
('Edison Fabricio', 'Tomala Pincay', 'El Ruso', '2412345678', '1986-09-30', 'Ecuatoriana', 'MASCULINO', 'Barrio Central', 'Santa Elena', '0976123456', 'etomala@mail.com', 'Pescador', 'ALTO', 71, TRUE, FALSE),
('Cristian David', 'Moreira Loor', NULL, '1312345671', '1992-07-08', 'Ecuatoriana', 'MASCULINO', 'Tarqui', 'Manta', '0965123456', NULL, 'Estibador', 'ALTO', 58, FALSE, FALSE),
('Ana Maria', 'Cedeno Zambrano', 'Anita', '0812345671', '1985-11-22', 'Ecuatoriana', 'FEMENINO', 'Av. Kennedy', 'Esmeraldas', '0954123456', 'acedeno@mail.com', 'Comerciante', 'ALTO', 65, FALSE, FALSE),
('Julio Cesar', 'Pluas Gonzalez', 'El Negro', '0712345671', '1983-04-05', 'Ecuatoriana', 'MASCULINO', 'Ciudadela Martha de Roldos', 'Guayaquil', '0943123456', NULL, 'Mecanico', 'ALTO', 69, TRUE, FALSE),
('Patricia Elena', 'Vaca Suarez', NULL, '1712345672', '1991-08-19', 'Ecuatoriana', 'FEMENINO', 'La Gasca', 'Quito', '0932123456', 'pvaca@mail.com', 'Secretaria', 'ALTO', 55, FALSE, FALSE),
('Darwin Alejandro', 'Bone Quijije', 'El Mono', '1312345672', '1989-02-14', 'Ecuatoriana', 'MASCULINO', 'Portoviejo Centro', 'Portoviejo', '0921123456', NULL, 'Agricultor', 'ALTO', 72, TRUE, TRUE),
('Gabriela Fernanda', 'Macias Alava', NULL, '0912345672', '1994-06-28', 'Ecuatoriana', 'FEMENINO', 'Urdesa', 'Guayaquil', '0910123456', 'gmacias@mail.com', 'Contadora', 'ALTO', 52, FALSE, FALSE),
('Ricardo Jose', 'Delgado Vera', 'El Cojo', '2312345671', '1977-10-03', 'Ecuatoriana', 'MASCULINO', 'Via Quevedo', 'Santo Domingo', '0999123456', NULL, 'Transportista', 'ALTO', 74, TRUE, FALSE),
('Mayra Alexandra', 'Chavez Mendoza', NULL, '0612345671', '1987-12-16', 'Ecuatoriana', 'FEMENINO', 'Centro', 'Babahoyo', '0988123456', 'mchavez@mail.com', 'Abogada', 'ALTO', 61, FALSE, FALSE),
('Kleber Antonio', 'Ponce Alcivar', 'El Tuerto', '0512345678', '1981-01-09', 'Ecuatoriana', 'MASCULINO', 'Sector Norte', 'Quevedo', '0977123456', NULL, 'Jornalero', 'ALTO', 67, TRUE, FALSE),
('Veronica Isabel', 'Reyes Moran', NULL, '1712345673', '1993-05-21', 'Ecuatoriana', 'FEMENINO', 'Cumbaya', 'Quito', '0966123456', 'vreyes@mail.com', 'Administradora', 'ALTO', 53, FALSE, FALSE),
('Byron Patricio', 'Saltos Guerrero', 'El Pelado', '0912345673', '1984-09-07', 'Ecuatoriana', 'MASCULINO', 'Duran', 'Duran', '0955123456', NULL, 'Soldador', 'ALTO', 70, TRUE, FALSE),
('Carmen Rocio', 'Veliz Carvajal', NULL, '1312345673', '1986-03-30', 'Ecuatoriana', 'FEMENINO', 'Bahia de Caraquez', 'Sucre', '0944123456', 'cveliz@mail.com', 'Profesora', 'ALTO', 56, FALSE, FALSE),

-- NIVEL MEDIO (15 personas)
('Andres Felipe', 'Guerrero Lopez', NULL, '1712345674', '1995-07-14', 'Ecuatoriana', 'MASCULINO', 'La Floresta', 'Quito', '0933123456', 'aguerrero@mail.com', 'Ingeniero', 'MEDIO', 38, FALSE, FALSE),
('Lorena Beatriz', 'Santana Pino', NULL, '0912345674', '1990-11-26', 'Ecuatoriana', 'FEMENINO', 'Samborondon', 'Samborondon', '0922123456', 'lsantana@mail.com', 'Arquitecta', 'MEDIO', 32, FALSE, FALSE),
('Jefferson Paul', 'Anchundia Cevallos', NULL, '1312345674', '1988-04-08', 'Ecuatoriana', 'MASCULINO', 'Jipijapa', 'Jipijapa', '0911123456', NULL, 'Comerciante', 'MEDIO', 45, FALSE, FALSE),
('Mariuxi Paola', 'Figueroa Bravo', NULL, '0812345674', '1992-08-20', 'Ecuatoriana', 'FEMENINO', 'Quininde', 'Quininde', '0900123456', 'mfigueroa@mail.com', 'Enfermera', 'MEDIO', 28, FALSE, FALSE),
('Erick Alexander', 'Montalvo Pinos', NULL, '2312345674', '1987-12-05', 'Ecuatoriana', 'MASCULINO', 'La Concordia', 'La Concordia', '0989123456', NULL, 'Mecanico', 'MEDIO', 41, FALSE, FALSE),
('Silvia Margarita', 'Oyague Bermeo', NULL, '0712345674', '1985-06-18', 'Ecuatoriana', 'FEMENINO', 'Pasaje', 'Pasaje', '0978123456', 'soyague@mail.com', 'Comerciante', 'MEDIO', 35, FALSE, FALSE),
('Kevin Josue', 'Palacios Vera', NULL, '1712345675', '1996-02-28', 'Ecuatoriana', 'MASCULINO', 'Conocoto', 'Quito', '0967123456', 'kpalacios@mail.com', 'Estudiante', 'MEDIO', 29, FALSE, FALSE),
('Lissette Andrea', 'Burgos Mero', NULL, '0912345675', '1991-10-11', 'Ecuatoriana', 'FEMENINO', 'Milagro', 'Milagro', '0956123456', NULL, 'Vendedora', 'MEDIO', 42, FALSE, FALSE),
('Christian Mauricio', 'Arroyo Mendez', NULL, '1312345675', '1989-05-24', 'Ecuatoriana', 'MASCULINO', 'Chone', 'Chone', '0945123456', 'carroyo@mail.com', 'Agricultor', 'MEDIO', 37, FALSE, FALSE),
('Jenny Patricia', 'Solorzano Giler', NULL, '0612345674', '1993-09-06', 'Ecuatoriana', 'FEMENINO', 'Vinces', 'Vinces', '0934123456', 'jsolorzano@mail.com', 'Secretaria', 'MEDIO', 31, FALSE, FALSE),
('Oswaldo Enrique', 'Cano Briones', NULL, '0512345674', '1982-01-19', 'Ecuatoriana', 'MASCULINO', 'Ventanas', 'Ventanas', '0923123456', NULL, 'Ganadero', 'MEDIO', 48, FALSE, FALSE),
('Adriana Marcela', 'Villavicencio Cruz', NULL, '2412345674', '1994-03-07', 'Ecuatoriana', 'FEMENINO', 'Libertad', 'La Libertad', '0912223456', 'avillavicencio@mail.com', 'Recepcionista', 'MEDIO', 26, FALSE, FALSE),
('Roberto Stalin', 'Chila Angulo', NULL, '0812345675', '1986-07-22', 'Ecuatoriana', 'MASCULINO', 'San Lorenzo', 'San Lorenzo', '0901123456', NULL, 'Pescador', 'MEDIO', 44, FALSE, FALSE),
('Martha Cecilia', 'Baque Lindao', NULL, '0912345676', '1988-11-15', 'Ecuatoriana', 'FEMENINO', 'Playas', 'Playas', '0890123456', 'mbaque@mail.com', 'Comerciante', 'MEDIO', 33, FALSE, FALSE),
('Luis Fernando', 'Prado Suarez', NULL, '1712345676', '1990-04-28', 'Ecuatoriana', 'MASCULINO', 'Sangolqui', 'Sangolqui', '0989012345', 'lprado@mail.com', 'Tecnico', 'MEDIO', 39, FALSE, FALSE),

-- NIVEL BAJO (10 personas)
('Maria Jose', 'Romero Alvarado', NULL, '1712345677', '1997-08-10', 'Ecuatoriana', 'FEMENINO', 'Tumbaco', 'Quito', '0978012345', 'mjromero@mail.com', 'Estudiante', 'BAJO', 12, FALSE, FALSE),
('Diego Armando', 'Perez Gonzalez', NULL, '0912345677', '1998-02-22', 'Ecuatoriana', 'MASCULINO', 'Daule', 'Daule', '0967012345', 'dperez@mail.com', 'Estudiante', 'BAJO', 8, FALSE, FALSE),
('Estefania Nicole', 'Castro Vega', NULL, '1312345677', '1996-06-05', 'Ecuatoriana', 'FEMENINO', 'Calceta', 'Calceta', '0956012345', 'ecastro@mail.com', 'Diseñadora', 'BAJO', 15, FALSE, FALSE),
('Bryan Steven', 'Moreira Alava', NULL, '0712345677', '1999-10-18', 'Ecuatoriana', 'MASCULINO', 'Huaquillas', 'Huaquillas', '0945012345', NULL, 'Estudiante', 'BAJO', 5, FALSE, FALSE),
('Camila Fernanda', 'Vera Intriago', NULL, '2312345677', '1997-12-30', 'Ecuatoriana', 'FEMENINO', 'El Carmen', 'El Carmen', '0934012345', 'cvera@mail.com', 'Contadora', 'BAJO', 18, FALSE, FALSE),
('Sebastian Andres', 'Navarrete Loor', NULL, '0612345677', '1995-04-12', 'Ecuatoriana', 'MASCULINO', 'Buena Fe', 'Buena Fe', '0923012345', 'snavarrete@mail.com', 'Agronomo', 'BAJO', 10, FALSE, FALSE),
('Valentina Sofia', 'Mendoza Chavez', NULL, '0512345677', '1998-08-25', 'Ecuatoriana', 'FEMENINO', 'Valencia', 'Valencia', '0912012345', 'vmendoza@mail.com', 'Psicologa', 'BAJO', 7, FALSE, FALSE),
('Mateo Nicolas', 'Bravo Ponce', NULL, '2412345677', '1996-01-07', 'Ecuatoriana', 'MASCULINO', 'Salinas', 'Salinas', '0901012345', 'mbravo@mail.com', 'Chef', 'BAJO', 14, FALSE, FALSE),
('Isabella Antonella', 'Loor Velez', NULL, '0812345677', '1999-05-19', 'Ecuatoriana', 'FEMENINO', 'Atacames', 'Atacames', '0890012345', NULL, 'Estudiante', 'BAJO', 3, FALSE, FALSE),
('Martin Alejandro', 'Garcia Palacios', NULL, '1712345678', '1997-09-01', 'Ecuatoriana', 'MASCULINO', 'Puembo', 'Quito', '0989001234', 'mgarcia@mail.com', 'Ingeniero', 'BAJO', 11, FALSE, FALSE);

-- =====================================================
-- 20 EMPRESAS FICTICIAS
-- =====================================================
INSERT INTO empresas (razon_social, nombre_comercial, ruc, tipo, actividad, direccion, ciudad, telefono, correo, sitio_web, nivel_riesgo, es_empresa_fachada) VALUES
-- Empresas fachada (5)
('Importadora del Pacifico S.A.', 'IMPACIFICO', '0991234567001', 'SA', 'Importacion de maquinaria', 'Av. de las Americas Km 2.5', 'Guayaquil', '042234567', 'info@impacifico.com', 'www.impacifico.com', 'CRITICO', TRUE),
('Transportes Andinos CIA. LTDA.', 'TRANSANDINOS', '1791234567001', 'CIA. LTDA.', 'Transporte de carga', 'Panamericana Norte Km 15', 'Quito', '022234567', 'contacto@transandinos.com', NULL, 'CRITICO', TRUE),
('Agropecuaria Costa Verde S.A.', 'AGROCOSTAVERDE', '1391234567001', 'SA', 'Agricultura y ganaderia', 'Via a la Costa Km 20', 'Guayaquil', '042345678', NULL, NULL, 'ALTO', TRUE),
('Inversiones Marinas del Ecuador', 'INVERMAR', '0891234567001', 'SA', 'Pesca y procesamiento', 'Malecon de Manta', 'Manta', '052234567', 'info@invermar.ec', 'www.invermar.ec', 'ALTO', TRUE),
('Constructora Horizonte Azul', 'CONSHORIZON', '0791234567001', 'SA', 'Construccion', 'Av. 9 de Octubre 100', 'Guayaquil', '042456789', 'ventas@conshorizon.com', NULL, 'CRITICO', TRUE),

-- Empresas bajo investigacion (10)
('Comercializadora Global Trade', 'GLOBALTRADE', '0912345678001', 'SA', 'Comercio exterior', 'Puerto Maritimo', 'Guayaquil', '042567890', 'info@globaltrade.ec', 'www.globaltrade.ec', 'ALTO', FALSE),
('Financiera Creditos del Sur', 'CREDISUR', '1712345678001', 'SA', 'Servicios financieros', 'Av. Amazonas 500', 'Quito', '022345678', 'atencion@credisur.com', 'www.credisur.com', 'ALTO', FALSE),
('Distribuidora de Alimentos Unidos', 'DIALIMENTOS', '0612345678001', 'CIA. LTDA.', 'Distribucion de alimentos', 'Sector Industrial', 'Babahoyo', '052456789', NULL, NULL, 'MEDIO', FALSE),
('Exportadora Bananera del Litoral', 'EXPOBANLIT', '0712345678001', 'SA', 'Exportacion de banano', 'Av. Principal', 'Machala', '072234567', 'export@expobanlit.com', 'www.expobanlit.com', 'MEDIO', FALSE),
('Servicios Logisticos Express', 'LOGEXPRESS', '2312345678001', 'CIA. LTDA.', 'Logistica y courier', 'Terminal Terrestre', 'Santo Domingo', '022567890', 'info@logexpress.ec', NULL, 'ALTO', FALSE),
('Inmobiliaria Terrenos del Ecuador', 'INMOTERR', '2412345678001', 'SA', 'Bienes raices', 'Av. Francisco de Orellana', 'Guayaquil', '042678901', 'ventas@inmoterr.com', 'www.inmoterr.com', 'MEDIO', FALSE),
('Compania de Taxis Ejecutivos', 'TAXIEJEC', '1312345678001', 'CIA. LTDA.', 'Transporte de pasajeros', 'Centro de Portoviejo', 'Portoviejo', '052567890', NULL, NULL, 'MEDIO', FALSE),
('Restaurant y Catering Delicias', 'DELICIASCATER', '0512345678001', 'UNIPERSONAL', 'Servicios de catering', 'Ciudadela Kennedy', 'Guayaquil', '042789012', 'pedidos@delicias.ec', NULL, 'BAJO', FALSE),
('Ferreteria Industrial del Norte', 'FERRINORTE', '1012345678001', 'CIA. LTDA.', 'Venta de materiales', 'Panamericana Norte', 'Ibarra', '062234567', 'ventas@ferrinorte.com', NULL, 'BAJO', FALSE),
('Clinica Medica Santa Maria', 'CLINICASM', '1112345678001', 'SA', 'Servicios de salud', 'Av. 10 de Agosto', 'Quito', '022678901', 'citas@clinicasm.com', 'www.clinicasm.com', 'BAJO', FALSE),

-- Empresas legitimas (5)
('Universidad Tecnologica del Ecuador', 'UNITEC', '1712345679001', 'FUNDACION', 'Educacion superior', 'Campus Norte', 'Quito', '022789012', 'info@unitec.edu.ec', 'www.unitec.edu.ec', 'BAJO', FALSE),
('Supermercados La Favorita', 'SUPERMAXI', '1791234568001', 'SA', 'Comercio minorista', 'Multiple locaciones', 'Quito', '022890123', 'atencion@supermaxi.com', 'www.supermaxi.com', 'BAJO', FALSE),
('Banco del Austro', 'AUSTRO', '0190123456001', 'SA', 'Banca', 'Av. Gran Colombia', 'Cuenca', '072890123', 'info@bancodelaustro.com', 'www.bancodelaustro.com', 'BAJO', FALSE),
('Farmacia Cruz Azul', 'CRUZAZUL', '0990123456001', 'CIA. LTDA.', 'Farmaceutica', 'Ciudadela Alborada', 'Guayaquil', '042901234', 'farmacias@cruzazul.ec', 'www.cruzazul.ec', 'BAJO', FALSE),
('Telefonica Ecuador', 'MOVISTAR', '1790123456001', 'SA', 'Telecomunicaciones', 'Av. Republica', 'Quito', '022901234', 'atencion@movistar.ec', 'www.movistar.com.ec', 'BAJO', FALSE);

-- =====================================================
-- 30 VEHICULOS FICTICIOS
-- =====================================================
INSERT INTO vehiculos (placa, marca, modelo, anio, color, tipo, numero_chasis, numero_motor, id_propietario, id_empresa, es_robado) VALUES
('PBA-1234', 'Toyota', 'Hilux', 2020, 'Blanco', 'Camioneta', 'JTFR1234567890123', 'MTR123456789', 1, NULL, FALSE),
('GUA-5678', 'Chevrolet', 'D-Max', 2019, 'Negro', 'Camioneta', 'CHEV5678901234567', 'MTR567890123', 2, NULL, FALSE),
('MNT-9012', 'Nissan', 'Frontier', 2021, 'Gris', 'Camioneta', 'NISS9012345678901', 'MTR901234567', 3, NULL, FALSE),
('ESM-3456', 'Toyota', 'Land Cruiser', 2022, 'Negro', 'SUV', 'TOYO3456789012345', 'MTR345678901', 4, NULL, FALSE),
('SDO-7890', 'Ford', 'Ranger', 2020, 'Azul', 'Camioneta', 'FORD7890123456789', 'MTR789012345', 5, NULL, FALSE),
('MCH-1357', 'Chevrolet', 'Traverse', 2021, 'Blanco', 'SUV', 'CHEV1357924680135', 'MTR135792468', 6, NULL, FALSE),
('QUI-2468', 'BMW', 'X5', 2022, 'Negro', 'SUV', 'BMWX2468013579246', 'MTR246801357', 7, NULL, FALSE),
('GYE-3579', 'Mercedes', 'GLE', 2021, 'Plata', 'SUV', 'MERC3579246801357', 'MTR357924680', 8, NULL, FALSE),
('GYE-4680', 'Audi', 'Q7', 2020, 'Negro', 'SUV', 'AUDI4680135792468', 'MTR468013579', 9, NULL, FALSE),
('BBH-5791', 'Toyota', 'Prado', 2019, 'Blanco', 'SUV', 'TOYO5791357924680', 'MTR579135792', 10, NULL, FALSE),
('QUI-6802', 'Hyundai', 'Tucson', 2022, 'Rojo', 'SUV', 'HYUN6802468013579', 'MTR680246801', 11, NULL, FALSE),
('GYE-7913', 'Kia', 'Sportage', 2021, 'Gris', 'SUV', 'KIAX7913579246801', 'MTR791357924', 12, NULL, FALSE),
('STE-8024', 'Nissan', 'X-Trail', 2020, 'Azul', 'SUV', 'NISS8024680135792', 'MTR802468013', 13, NULL, FALSE),
('MNT-9135', 'Chevrolet', 'Aveo', 2019, 'Blanco', 'Sedan', 'CHEV9135792468013', 'MTR913579246', 14, NULL, FALSE),
('ESM-0246', 'Toyota', 'Corolla', 2021, 'Gris', 'Sedan', 'TOYO0246801357924', 'MTR024680135', 15, NULL, FALSE),
('QUI-1358', 'Hyundai', 'Accent', 2020, 'Negro', 'Sedan', 'HYUN1358024680135', 'MTR135802468', NULL, 1, FALSE),
('GYE-2469', 'Kia', 'Rio', 2022, 'Rojo', 'Sedan', 'KIAX2469135802468', 'MTR246913580', NULL, 1, FALSE),
('MCH-3570', 'Chevrolet', 'Spark', 2019, 'Amarillo', 'Hatchback', 'CHEV3570246913580', 'MTR357024691', NULL, 2, FALSE),
('SDO-4681', 'Suzuki', 'Swift', 2021, 'Blanco', 'Hatchback', 'SUZU4681357024691', 'MTR468135702', NULL, 3, FALSE),
('GYE-5792', 'Mazda', '3', 2020, 'Azul', 'Sedan', 'MAZD5792468135702', 'MTR579246813', 26, NULL, FALSE),
-- Vehiculos robados
('ROB-0001', 'Toyota', 'Hilux', 2022, 'Blanco', 'Camioneta', 'ROBO0001234567890', 'ROBO00012345', NULL, NULL, TRUE),
('ROB-0002', 'Chevrolet', 'D-Max', 2021, 'Negro', 'Camioneta', 'ROBO0002345678901', 'ROBO00023456', NULL, NULL, TRUE),
('ROB-0003', 'Ford', 'Ranger', 2020, 'Gris', 'Camioneta', 'ROBO0003456789012', 'ROBO00034567', NULL, NULL, TRUE),
('ROB-0004', 'Nissan', 'Frontier', 2022, 'Blanco', 'Camioneta', 'ROBO0004567890123', 'ROBO00045678', NULL, NULL, TRUE),
('ROB-0005', 'BMW', 'X5', 2021, 'Negro', 'SUV', 'ROBO0005678901234', 'ROBO00056789', NULL, NULL, TRUE),
-- Vehiculos adicionales
('ADD-1111', 'Volkswagen', 'Amarok', 2021, 'Gris', 'Camioneta', 'VOLK1111111111111', 'MTRVK1111111', 27, NULL, FALSE),
('ADD-2222', 'Mitsubishi', 'L200', 2020, 'Rojo', 'Camioneta', 'MITS2222222222222', 'MTRMIT222222', 28, NULL, FALSE),
('ADD-3333', 'Great Wall', 'Wingle', 2019, 'Blanco', 'Camioneta', 'GREA3333333333333', 'MTRGW3333333', 29, NULL, FALSE),
('ADD-4444', 'JAC', 'T6', 2022, 'Negro', 'Camioneta', 'JACX4444444444444', 'MTRJAC444444', 30, NULL, FALSE),
('ADD-5555', 'Renault', 'Duster', 2021, 'Azul', 'SUV', 'RENA5555555555555', 'MTRREN555555', 31, NULL, FALSE);

-- =====================================================
-- 15 CASOS CRIMINALES FICTICIOS
-- =====================================================
INSERT INTO casos_criminales (numero_caso, titulo, descripcion, tipo_delito, categoria, estado, nivel_prioridad, fecha_inicio, ciudad, fiscal_asignado) VALUES
('CASO-2021-001', 'Red de narcotrafico Costa Norte', 'Investigacion de red de distribucion de sustancias ilicitas desde la costa norte hacia el interior del pais. Involucra multiples provincias.', 'Trafico de sustancias controladas', 'NARCOTRAFICO', 'EN_INVESTIGACION', 'CRITICA', '2021-03-15', 'Esmeraldas', 'Dra. Patricia Mendoza'),
('CASO-2021-002', 'Lavado de activos Empresas Fachada', 'Esquema de lavado de dinero mediante empresas de construccion e importacion. Flujos financieros sospechosos detectados.', 'Lavado de activos', 'LAVADO_ACTIVOS', 'EN_INVESTIGACION', 'CRITICA', '2021-06-20', 'Guayaquil', 'Dr. Roberto Alvarado'),
('CASO-2022-001', 'Banda de robo de vehiculos', 'Organizacion dedicada al robo y desmantelamiento de vehiculos de alta gama. Opera en Quito y Guayaquil.', 'Robo de vehiculos', 'ROBO', 'ABIERTO', 'ALTA', '2022-01-10', 'Quito', 'Dr. Carlos Vera'),
('CASO-2022-002', 'Fraude bancario sistematico', 'Estafa mediante clonacion de tarjetas y phishing. Mas de 200 victimas identificadas.', 'Fraude electronico', 'FRAUDE', 'EN_INVESTIGACION', 'ALTA', '2022-03-25', 'Guayaquil', 'Dra. Maria Sanchez'),
('CASO-2022-003', 'Red de trata de personas', 'Investigacion de red que opera desde la frontera norte. Victimas menores de edad identificadas.', 'Trata de personas', 'TRATA_PERSONAS', 'EN_INVESTIGACION', 'CRITICA', '2022-05-08', 'Tulcan', 'Dr. Luis Paredes'),
('CASO-2022-004', 'Extorsion a comerciantes', 'Banda que extorsiona a comerciantes del sector sur de Guayaquil. Multiples denuncias recibidas.', 'Extorsion', 'EXTORSION', 'ABIERTO', 'ALTA', '2022-07-12', 'Guayaquil', 'Dra. Ana Briones'),
('CASO-2023-001', 'Homicidio sector industrial', 'Homicidio de empresario en zona industrial. Indicios de ajuste de cuentas.', 'Homicidio calificado', 'HOMICIDIO', 'EN_INVESTIGACION', 'CRITICA', '2023-02-18', 'Duran', 'Dr. Fernando Loor'),
('CASO-2023-002', 'Contrabando de mercaderia', 'Ingreso ilegal de mercaderia por puertos menores. Evasion de impuestos estimada en millones.', 'Contrabando', 'FRAUDE', 'ABIERTO', 'NORMAL', '2023-04-05', 'Manta', 'Dra. Silvia Chavez'),
('CASO-2023-003', 'Secuestro express Samborondon', 'Serie de secuestros express en zonas residenciales de alto nivel economico.', 'Secuestro', 'SECUESTRO', 'EN_INVESTIGACION', 'CRITICA', '2023-06-22', 'Samborondon', 'Dr. Jorge Mendez'),
('CASO-2023-004', 'Corrupcion municipio costero', 'Sobornos y malversacion de fondos en municipio costero. Funcionarios publicos involucrados.', 'Peculado', 'CORRUPCION', 'ABIERTO', 'ALTA', '2023-08-30', 'Playas', 'Dra. Carmen Ponce'),
('CASO-2023-005', 'Ciberdelito bancario', 'Ataque informatico a sistema bancario. Transferencias fraudulentas detectadas.', 'Delito informatico', 'CIBERDELITO', 'EN_INVESTIGACION', 'ALTA', '2023-10-15', 'Quito', 'Dr. Ricardo Vera'),
('CASO-2024-001', 'Narcotrafico via maritima', 'Interceptacion de embarcacion con cargamento de sustancias. Ruta desde el sur.', 'Narcotrafico maritimo', 'NARCOTRAFICO', 'ABIERTO', 'CRITICA', '2024-01-08', 'Puerto Bolivar', 'Dra. Lorena Macias'),
('CASO-2024-002', 'Mineria ilegal frontera', 'Explotacion ilegal de recursos en zona fronteriza. Dano ambiental severo.', 'Mineria ilegal', 'OTRO', 'ABIERTO', 'NORMAL', '2024-02-20', 'Zamora', 'Dr. Pablo Guerrero'),
('CASO-2021-003', 'Homicidio caso cerrado', 'Homicidio resuelto. Perpetrador identificado y condenado.', 'Homicidio', 'HOMICIDIO', 'CERRADO', 'NORMAL', '2021-09-10', 'Cuenca', 'Dra. Gabriela Vega'),
('CASO-2020-001', 'Fraude caso archivado', 'Caso de fraude archivado por prescripcion. Investigacion inconclusa.', 'Fraude', 'FRAUDE', 'ARCHIVADO', 'BAJA', '2020-05-15', 'Ambato', 'Dr. Edison Morales');

-- =====================================================
-- VINCULACION PERSONAS-CASOS
-- =====================================================
INSERT INTO personas_casos (id_caso, id_persona, rol, descripcion) VALUES
-- CASO-2021-001 (Narcotrafico)
(1, 1, 'IMPUTADO', 'Presunto cabecilla de la organizacion'),
(1, 2, 'IMPUTADO', 'Segundo al mando, coordina operaciones'),
(1, 4, 'SOSPECHOSO', 'Operador logistico en Esmeraldas'),
(1, 5, 'SOSPECHOSO', 'Transportista de la organizacion'),
(1, 11, 'SOSPECHOSO', 'Conductor de la red'),
-- CASO-2021-002 (Lavado de activos)
(2, 3, 'IMPUTADO', 'Contador que maquilla los estados financieros'),
(2, 7, 'IMPUTADO', 'Propietario de empresas fachada'),
(2, 8, 'IMPUTADO', 'Socia de empresas investigadas'),
(2, 9, 'SOSPECHOSO', 'Profesional que facilita transacciones'),
(2, 19, 'TESTIGO', 'Empleada con conocimiento de operaciones'),
-- CASO-2022-001 (Robo vehiculos)
(3, 18, 'SOSPECHOSO', 'Posible vinculo con desmantelamiento'),
(3, 24, 'SOSPECHOSO', 'Conocimiento de mecanica automotriz'),
(3, 22, 'TESTIGO', 'Vio movimientos sospechosos'),
-- CASO-2022-002 (Fraude bancario)
(4, 9, 'SOSPECHOSO', 'Acceso a sistemas bancarios'),
(4, 19, 'COLABORADOR', 'Proporciono informacion relevante'),
-- CASO-2022-003 (Trata de personas)
(5, 4, 'IMPUTADO', 'Operador en la frontera'),
(5, 12, 'SOSPECHOSO', 'Posible reclutador'),
(5, 15, 'TESTIGO', 'Testigo protegido'),
-- CASO-2022-004 (Extorsion)
(6, 6, 'SOSPECHOSO', 'Reportes de presencia en la zona'),
(6, 16, 'SOSPECHOSO', 'Vinculado a cobros'),
-- CASO-2023-001 (Homicidio)
(7, 10, 'SOSPECHOSO', 'Conflicto comercial con la victima'),
(7, 1, 'SOSPECHOSO', 'Posible ordenante'),
-- CASO-2023-003 (Secuestro)
(9, 2, 'SOSPECHOSO', 'Patrones similares a operaciones previas'),
(9, 11, 'SOSPECHOSO', 'Conductor identificado'),
-- CASO-2021-003 (Cerrado)
(14, 20, 'CONDENADO', 'Sentenciado a 12 anos de prision');

-- =====================================================
-- VINCULACION EMPRESAS-CASOS
-- =====================================================
INSERT INTO empresas_casos (id_caso, id_empresa, rol, descripcion) VALUES
(2, 1, 'Empresa fachada principal', 'Utilizada para facturacion ficticia'),
(2, 2, 'Empresa de transporte', 'Movimiento de mercancias sin registro real'),
(2, 3, 'Empresa fachada secundaria', 'Agricultura ficticia para justificar ingresos'),
(2, 5, 'Empresa constructora', 'Contratos inflados para lavar dinero'),
(1, 4, 'Empresa pesquera', 'Posible cobertura para transporte maritimo'),
(8, 6, 'Comercializadora investigada', 'Posible evasion de impuestos'),
(3, 7, 'Financiera sospechosa', 'Financiamiento de compra de vehiculos');

-- =====================================================
-- 40 HUELLAS DACTILARES FICTICIAS
-- =====================================================
INSERT INTO huellas_dactilares (codigo_huella, id_persona, dedo, hash_minutiae, calidad, tipo_sensor, origen, id_caso_origen, registrado_por) VALUES
-- Huellas asociadas a personas (25)
('HD-0001-A', 1, 'PULGAR_DERECHO', 'a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2', 'ALTA', 'Optico', 'Registro policial', NULL, 'Oficial Martinez'),
('HD-0002-B', 1, 'INDICE_DERECHO', 'b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3', 'ALTA', 'Optico', 'Registro policial', NULL, 'Oficial Martinez'),
('HD-0003-C', 2, 'PULGAR_DERECHO', 'c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4', 'MUY_ALTA', 'Capacitivo', 'Detencion', 1, 'Perito Gonzalez'),
('HD-0004-D', 3, 'PULGAR_DERECHO', 'd4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5', 'ALTA', 'Optico', 'Proceso judicial', 2, 'Perito Sanchez'),
('HD-0005-E', 4, 'INDICE_DERECHO', 'e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6', 'MEDIA', 'Optico', 'Escena del crimen', 1, 'Perito Lopez'),
('HD-0006-F', 5, 'PULGAR_DERECHO', 'f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1', 'ALTA', 'Capacitivo', 'Detencion', 1, 'Oficial Vera'),
('HD-0007-G', 6, 'PULGAR_DERECHO', 'a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2', 'MEDIA', 'Optico', 'Registro policial', NULL, 'Oficial Paredes'),
('HD-0008-H', 7, 'INDICE_DERECHO', 'b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3', 'ALTA', 'Capacitivo', 'Proceso judicial', 2, 'Perito Gonzalez'),
('HD-0009-I', 8, 'PULGAR_DERECHO', 'c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4', 'ALTA', 'Optico', 'Detencion', 2, 'Oficial Martinez'),
('HD-0010-J', 9, 'PULGAR_DERECHO', 'd4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5', 'MEDIA', 'Optico', 'Registro voluntario', NULL, 'Perito Sanchez'),
('HD-0011-K', 10, 'INDICE_DERECHO', 'e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6', 'ALTA', 'Capacitivo', 'Detencion', NULL, 'Oficial Lopez'),
('HD-0012-L', 11, 'PULGAR_DERECHO', 'f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7', 'MEDIA', 'Optico', 'Escena del crimen', 1, 'Perito Vera'),
('HD-0013-M', 12, 'PULGAR_DERECHO', 'g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8', 'ALTA', 'Optico', 'Registro policial', NULL, 'Oficial Paredes'),
('HD-0014-N', 15, 'INDICE_DERECHO', 'h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9', 'MEDIA', 'Optico', 'Registro voluntario', NULL, 'Oficial Martinez'),
('HD-0015-O', 16, 'PULGAR_DERECHO', 'i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0', 'ALTA', 'Capacitivo', 'Detencion', 6, 'Perito Gonzalez'),
('HD-0016-P', 18, 'PULGAR_DERECHO', 'j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1b2c3d4e5f6g7h8i9j0a1', 'MEDIA', 'Optico', 'Escena del crimen', 3, 'Perito Sanchez'),
('HD-0017-Q', 20, 'INDICE_DERECHO', 'k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2', 'MUY_ALTA', 'Capacitivo', 'Sentencia judicial', 14, 'Perito Lopez'),
('HD-0018-R', 22, 'PULGAR_DERECHO', 'l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3', 'ALTA', 'Optico', 'Registro policial', NULL, 'Oficial Vera'),
('HD-0019-S', 24, 'PULGAR_DERECHO', 'm3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4', 'MEDIA', 'Optico', 'Investigacion', 3, 'Perito Paredes'),
('HD-0020-T', 26, 'INDICE_DERECHO', 'n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5', 'ALTA', 'Optico', 'Registro voluntario', NULL, 'Oficial Martinez'),
('HD-0021-U', 28, 'PULGAR_DERECHO', 'o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6', 'MEDIA', 'Optico', 'Registro policial', NULL, 'Oficial Gonzalez'),
('HD-0022-V', 30, 'PULGAR_DERECHO', 'p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7', 'ALTA', 'Capacitivo', 'Registro voluntario', NULL, 'Perito Sanchez'),
('HD-0023-W', 35, 'INDICE_DERECHO', 'q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8', 'MEDIA', 'Optico', 'Registro policial', NULL, 'Oficial Lopez'),
('HD-0024-X', 40, 'PULGAR_DERECHO', 'r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9', 'ALTA', 'Optico', 'Registro voluntario', NULL, 'Oficial Vera'),
('HD-0025-Y', 45, 'PULGAR_DERECHO', 's9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0k1l2m3n4o5p6q7r8s9t0', 'MEDIA', 'Optico', 'Registro policial', NULL, 'Perito Paredes'),
-- Huellas SIN persona identificada (15) - Encontradas en escenas
('HD-0026-Z', NULL, 'PULGAR_DERECHO', 'x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2', 'BAJA', 'Optico', 'Escena del crimen', 1, 'Perito Lopez'),
('HD-0027-A', NULL, 'INDICE_DERECHO', 'y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3', 'MEDIA', 'Optico', 'Escena del crimen', 1, 'Perito Lopez'),
('HD-0028-B', NULL, 'MEDIO_DERECHO', 'z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4', 'BAJA', 'Optico', 'Vehiculo robado', 3, 'Perito Sanchez'),
('HD-0029-C', NULL, 'PULGAR_IZQUIERDO', 'a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5', 'MEDIA', 'Optico', 'Escena del crimen', 7, 'Perito Gonzalez'),
('HD-0030-D', NULL, 'INDICE_DERECHO', 'b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6', 'ALTA', 'Capacitivo', 'Escena del crimen', 7, 'Perito Gonzalez'),
('HD-0031-E', NULL, 'PULGAR_DERECHO', 'c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7', 'MEDIA', 'Optico', 'Escena secuestro', 9, 'Perito Vera'),
('HD-0032-F', NULL, 'ANULAR_DERECHO', 'd7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8', 'BAJA', 'Optico', 'Vehiculo abandonado', 3, 'Perito Sanchez'),
('HD-0033-G', NULL, 'PULGAR_DERECHO', 'e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9', 'MEDIA', 'Optico', 'Documento falsificado', 4, 'Perito Lopez'),
('HD-0034-H', NULL, 'INDICE_IZQUIERDO', 'f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0', 'ALTA', 'Optico', 'Escena del crimen', 6, 'Perito Paredes'),
('HD-0035-I', NULL, 'PULGAR_DERECHO', 'g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1y2z3a4b5c6d7e8f9g0x1', 'MEDIA', 'Optico', 'Bodega allanada', 1, 'Perito Martinez'),
('HD-0036-J', NULL, 'MENIQUE_DERECHO', 'h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2', 'BAJA', 'Optico', 'Escena del crimen', 5, 'Perito Gonzalez'),
('HD-0037-K', NULL, 'PULGAR_DERECHO', 'i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3', 'MEDIA', 'Optico', 'Vehiculo sospechoso', 12, 'Perito Vera'),
('HD-0038-L', NULL, 'INDICE_DERECHO', 'j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4', 'ALTA', 'Capacitivo', 'Escena mineria ilegal', 13, 'Perito Sanchez'),
('HD-0039-M', NULL, 'PULGAR_IZQUIERDO', 'k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5', 'MEDIA', 'Optico', 'Frontera norte', 5, 'Perito Lopez'),
('HD-0040-N', NULL, 'PULGAR_DERECHO', 'l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6n7o8p9q0h1i2j3k4l5m6', 'BAJA', 'Optico', 'Oficina allanada', 10, 'Perito Paredes');

-- =====================================================
-- 30 PERFILES DE ADN FICTICIOS
-- =====================================================
INSERT INTO perfiles_adn (codigo_adn, id_persona, locus_d3s1358, locus_vwa, locus_fga, locus_d8s1179, locus_d21s11, locus_d18s51, locus_d5s818, locus_d13s317, locus_d7s820, locus_amelogenina, tipo_muestra, origen, laboratorio, analista, id_caso_origen) VALUES
-- ADN asociado a personas (20)
('ADN-0001-A', 1, '15,17', '16,18', '21,24', '13,14', '29,30', '14,17', '11,12', '11,12', '10,11', 'X,Y', 'SANGRE', 'Detencion', 'Laboratorio Nacional Forense', 'Dr. Perez', 1),
('ADN-0002-B', 2, '14,16', '17,19', '22,25', '12,15', '28,31', '15,18', '10,13', '10,13', '9,12', 'X,Y', 'SALIVA', 'Proceso judicial', 'Laboratorio Nacional Forense', 'Dr. Perez', 1),
('ADN-0003-C', 3, '16,18', '15,17', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', 'X,Y', 'SANGRE', 'Investigacion', 'Laboratorio Criminalistica', 'Dra. Mora', 2),
('ADN-0004-D', 4, '15,16', '16,20', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', 'X,Y', 'SALIVA', 'Detencion', 'Laboratorio Nacional Forense', 'Dr. Perez', 1),
('ADN-0005-E', 5, '17,19', '14,16', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dra. Mora', 1),
('ADN-0006-F', 6, '14,15', '18,20', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', 'X,Y', 'SALIVA', 'Registro policial', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL),
('ADN-0007-G', 7, '16,17', '15,18', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', 'X,Y', 'SANGRE', 'Proceso judicial', 'Laboratorio Criminalistica', 'Dra. Mora', 2),
('ADN-0008-H', 8, '15,18', '17,19', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', 'X,X', 'SALIVA', 'Investigacion', 'Laboratorio Nacional Forense', 'Dr. Perez', 2),
('ADN-0009-I', 9, '14,17', '16,18', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', 'X,Y', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dr. Gomez', NULL),
('ADN-0010-J', 10, '16,19', '14,17', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', 'X,Y', 'SALIVA', 'Investigacion', 'Laboratorio Nacional Forense', 'Dra. Mora', NULL),
('ADN-0011-K', 11, '15,16', '18,20', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dr. Perez', 1),
('ADN-0012-L', 12, '17,18', '15,17', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', 'X,Y', 'SALIVA', 'Registro policial', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL),
('ADN-0013-M', 15, '14,16', '16,19', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', 'X,X', 'SANGRE', 'Proceso proteccion', 'Laboratorio Criminalistica', 'Dra. Mora', 5),
('ADN-0014-N', 18, '15,17', '17,20', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', 'X,Y', 'SALIVA', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dr. Perez', 3),
('ADN-0015-O', 20, '16,18', '14,16', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', 'X,Y', 'SANGRE', 'Sentencia judicial', 'Laboratorio Criminalistica', 'Dr. Gomez', 14),
('ADN-0016-P', 22, '14,15', '18,21', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', 'X,Y', 'SALIVA', 'Testigo', 'Laboratorio Nacional Forense', 'Dra. Mora', 3),
('ADN-0017-Q', 26, '17,19', '15,18', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', 'X,Y', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dr. Perez', NULL),
('ADN-0018-R', 30, '15,16', '17,19', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', 'X,Y', 'SALIVA', 'Registro voluntario', 'Laboratorio Nacional Forense', 'Dr. Gomez', NULL),
('ADN-0019-S', 35, '16,17', '16,18', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', 'X,X', 'SANGRE', 'Registro voluntario', 'Laboratorio Criminalistica', 'Dra. Mora', NULL),
('ADN-0020-T', 40, '14,18', '14,17', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', 'X,Y', 'SALIVA', 'Registro voluntario', 'Laboratorio Nacional Forense', 'Dr. Perez', NULL),
-- ADN SIN persona identificada (10) - Encontrados en escenas
('ADN-0021-U', NULL, '15,17', '18,20', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dr. Perez', 7),
('ADN-0022-V', NULL, '16,18', '15,17', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', 'X,Y', 'SANGRE', 'Escena del crimen', 'Laboratorio Criminalistica', 'Dra. Mora', 7),
('ADN-0023-W', NULL, '14,16', '16,19', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', 'X,Y', 'SEMEN', 'Escena trata', 'Laboratorio Nacional Forense', 'Dr. Gomez', 5),
('ADN-0024-X', NULL, '17,19', '17,20', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', 'X,Y', 'SALIVA', 'Vehiculo secuestro', 'Laboratorio Criminalistica', 'Dr. Perez', 9),
('ADN-0025-Y', NULL, '15,16', '14,16', '21,24', '13,15', '29,31', '14,17', '11,13', '11,13', '10,12', 'X,X', 'CABELLO', 'Escena del crimen', 'Laboratorio Nacional Forense', 'Dra. Mora', 6),
('ADN-0026-Z', NULL, '16,17', '18,21', '22,25', '12,14', '28,30', '15,18', '10,12', '10,12', '9,11', 'X,Y', 'SANGRE', 'Embarcacion', 'Laboratorio Criminalistica', 'Dr. Gomez', 12),
('ADN-0027-A', NULL, '14,15', '15,18', '20,23', '14,16', '30,32', '13,16', '12,14', '12,14', '11,13', 'X,Y', 'TEJIDO', 'Escena mineria', 'Laboratorio Nacional Forense', 'Dr. Perez', 13),
('ADN-0028-B', NULL, '17,18', '17,19', '23,26', '11,13', '27,29', '16,19', '9,11', '9,11', '8,10', 'X,Y', 'SANGRE', 'Escena corrupcion', 'Laboratorio Criminalistica', 'Dra. Mora', 10),
('ADN-0029-C', NULL, '15,17', '16,18', '19,22', '15,17', '31,33', '12,15', '13,15', '13,15', '12,14', 'X,X', 'CABELLO', 'Escena ciberdelito', 'Laboratorio Nacional Forense', 'Dr. Gomez', 11),
('ADN-0030-D', NULL, '16,18', '14,17', '24,27', '10,12', '26,28', '17,20', '8,10', '8,10', '7,9', 'X,Y', 'SALIVA', 'Contrabando', 'Laboratorio Criminalistica', 'Dr. Perez', 8);

-- =====================================================
-- RELACIONES ENTRE PERSONAS (60+)
-- =====================================================
INSERT INTO relaciones_personas (id_persona_a, id_persona_b, tipo_relacion, descripcion, nivel_confianza, fuente) VALUES
-- Red de narcotrafico (personas 1-5, 11)
(1, 2, 'SOCIO_NEGOCIO', 'Socios en operaciones ilicitas', 'CONFIRMADO', 'Investigacion policial'),
(1, 3, 'SOCIO_NEGOCIO', 'Vinculo financiero', 'CONFIRMADO', 'Registros bancarios'),
(1, 7, 'SOCIO_NEGOCIO', 'Socios en empresas', 'CONFIRMADO', 'Registro mercantil'),
(2, 4, 'COMPLICE', 'Coordinacion operativa', 'PROBABLE', 'Vigilancia'),
(2, 5, 'COMPLICE', 'Operaciones de transporte', 'CONFIRMADO', 'Interceptaciones'),
(4, 5, 'CONTACTO_CONOCIDO', 'Vistos juntos en multiples ocasiones', 'PROBABLE', 'Vigilancia'),
(5, 11, 'LABORAL', 'Conductor para operaciones', 'CONFIRMADO', 'Testimonios'),
(1, 11, 'COMPLICE', 'Bajo ordenes directas', 'PROBABLE', 'Investigacion'),
-- Red de lavado de activos (personas 3, 7, 8, 9)
(3, 7, 'SOCIO_NEGOCIO', 'Contador de empresas', 'CONFIRMADO', 'Documentos'),
(3, 8, 'SOCIO_NEGOCIO', 'Manejo conjunto de empresas', 'CONFIRMADO', 'Registro mercantil'),
(7, 8, 'ROMANTICA', 'Pareja sentimental', 'CONFIRMADO', 'Investigacion'),
(8, 9, 'CONTACTO_CONOCIDO', 'Reuniones frecuentes', 'PROBABLE', 'Vigilancia'),
(7, 9, 'SOCIO_NEGOCIO', 'Transacciones medicas', 'SOSPECHOSO', 'Registros bancarios'),
-- Conexiones persona 6
(6, 1, 'CONTACTO_CONOCIDO', 'Comunicaciones telefónicas', 'PROBABLE', 'Interceptaciones'),
(6, 16, 'COMPLICE', 'Operaciones de extorsion', 'PROBABLE', 'Investigacion'),
-- Conexiones persona 10
(10, 1, 'SOCIO_NEGOCIO', 'Negocios ganaderos', 'SOSPECHOSO', 'Investigacion'),
(10, 6, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Registros civiles'),
-- Red de robo vehiculos
(18, 24, 'COMPLICE', 'Trabajan juntos en taller', 'PROBABLE', 'Investigacion'),
(18, 16, 'CONTACTO_CONOCIDO', 'Vistos en reuniones', 'SOSPECHOSO', 'Vigilancia'),
-- Conexiones familiares legitimas
(26, 27, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Registros civiles'),
(41, 42, 'FAMILIAR', 'Madre e hija', 'CONFIRMADO', 'Registros civiles'),
(45, 46, 'FAMILIAR', 'Esposos', 'CONFIRMADO', 'Registros civiles'),
-- Conexiones laborales
(19, 8, 'LABORAL', 'Empleada en empresa', 'CONFIRMADO', 'Nomina'),
(19, 3, 'LABORAL', 'Trabaja con contador', 'CONFIRMADO', 'Testimonios'),
-- Mas conexiones de la red principal
(2, 6, 'MISMO_TELEFONO', 'Comparten linea telefonica', 'CONFIRMADO', 'Registros telefonicos'),
(4, 12, 'CONTACTO_CONOCIDO', 'Misma zona de operacion', 'PROBABLE', 'Vigilancia'),
(5, 12, 'LABORAL', 'Transportistas', 'SOSPECHOSO', 'Investigacion'),
(1, 10, 'TRANSACCION_FINANCIERA', 'Transferencias bancarias', 'CONFIRMADO', 'Registros bancarios'),
(2, 10, 'CONTACTO_CONOCIDO', 'Reuniones en Babahoyo', 'PROBABLE', 'Vigilancia'),
-- Red de trata (4, 12, 15 testigo)
(4, 12, 'COMPLICE', 'Operacion fronteriza', 'PROBABLE', 'Investigacion'),
-- Conexiones de secuestro
(2, 11, 'COMPLICE', 'Conductor en secuestros', 'PROBABLE', 'Investigacion'),
-- Conexiones cruzadas
(7, 3, 'MISMO_DOMICILIO', 'Oficinas en misma direccion', 'CONFIRMADO', 'Registros'),
(9, 7, 'TRANSACCION_FINANCIERA', 'Pagos por servicios', 'CONFIRMADO', 'Bancarios'),
-- Persona 20 (condenada)
(20, 15, 'CONTACTO_CONOCIDO', 'Conocidos previo al crimen', 'CONFIRMADO', 'Juicio'),
-- Conexiones adicionales para grafo mas completo
(11, 12, 'CONTACTO_CONOCIDO', 'Trabajan misma ruta', 'PROBABLE', 'Testimonios'),
(13, 14, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Civil'),
(15, 16, 'CONTACTO_CONOCIDO', 'Vecinos', 'CONFIRMADO', 'Investigacion'),
(17, 18, 'LABORAL', 'Misma empresa', 'CONFIRMADO', 'Nomina'),
(21, 22, 'FAMILIAR', 'Cunados', 'CONFIRMADO', 'Civil'),
(23, 24, 'CONTACTO_CONOCIDO', 'Amigos de infancia', 'CONFIRMADO', 'Testimonios'),
(25, 26, 'LABORAL', 'Colegas de trabajo', 'CONFIRMADO', 'Nomina'),
(28, 29, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Civil'),
(31, 32, 'ROMANTICA', 'Pareja', 'CONFIRMADO', 'Redes sociales'),
(33, 34, 'CONTACTO_CONOCIDO', 'Vecinos', 'CONFIRMADO', 'Testimonios'),
(36, 37, 'LABORAL', 'Companeros universidad', 'CONFIRMADO', 'Registros'),
(38, 39, 'FAMILIAR', 'Primos', 'CONFIRMADO', 'Civil'),
(43, 44, 'CONTACTO_CONOCIDO', 'Amigos', 'CONFIRMADO', 'Redes sociales'),
(47, 48, 'LABORAL', 'Misma oficina', 'CONFIRMADO', 'Nomina'),
(49, 50, 'FAMILIAR', 'Hermanos', 'CONFIRMADO', 'Civil'),
-- Mas conexiones criminales
(1, 4, 'COMUNICACION', 'Llamadas frecuentes', 'CONFIRMADO', 'Interceptaciones'),
(2, 7, 'TRANSACCION_FINANCIERA', 'Transferencias', 'CONFIRMADO', 'Bancarios'),
(3, 9, 'SOCIO_NEGOCIO', 'Facturacion cruzada', 'PROBABLE', 'Investigacion'),
(6, 10, 'CONTACTO_CONOCIDO', 'Vistos juntos', 'SOSPECHOSO', 'Vigilancia'),
(8, 10, 'TRANSACCION_FINANCIERA', 'Inversiones', 'PROBABLE', 'Bancarios'),
(1, 8, 'SOCIO_NEGOCIO', 'Participacion empresarial', 'CONFIRMADO', 'Mercantil'),
(2, 3, 'COMUNICACION', 'Coordinacion', 'CONFIRMADO', 'Interceptaciones'),
(4, 6, 'MISMO_TELEFONO', 'Linea compartida', 'CONFIRMADO', 'Telefonicos'),
(5, 6, 'CONTACTO_CONOCIDO', 'Zona comun', 'PROBABLE', 'Vigilancia'),
(9, 10, 'SOCIO_NEGOCIO', 'Negocios medicos', 'SOSPECHOSO', 'Investigacion');

-- =====================================================
-- RELACIONES PERSONA-EMPRESA (30)
-- =====================================================
INSERT INTO relaciones_persona_empresa (id_persona, id_empresa, cargo, porcentaje_participacion, es_actual, fecha_inicio) VALUES
-- Empresas fachada
(7, 1, 'Gerente General', 60.00, TRUE, '2018-01-15'),
(8, 1, 'Socia', 40.00, TRUE, '2018-01-15'),
(1, 2, 'Accionista Oculto', 70.00, TRUE, '2019-03-20'),
(5, 2, 'Conductor', NULL, TRUE, '2020-06-01'),
(3, 3, 'Contador', NULL, TRUE, '2019-08-10'),
(10, 3, 'Propietario registrado', 80.00, TRUE, '2017-05-15'),
(4, 4, 'Gerente de operaciones', 30.00, TRUE, '2020-02-28'),
(2, 4, 'Socio oculto', 50.00, TRUE, '2020-02-28'),
(1, 5, 'Inversionista', 45.00, TRUE, '2021-01-10'),
(7, 5, 'Representante legal', NULL, TRUE, '2021-01-10'),
-- Empresas bajo investigacion
(8, 6, 'Directora', 25.00, TRUE, '2019-11-20'),
(9, 7, 'Asesor medico', NULL, FALSE, '2020-03-15'),
(19, 7, 'Asistente administrativa', NULL, TRUE, '2021-06-01'),
(11, 10, 'Conductor', NULL, TRUE, '2022-01-15'),
(12, 10, 'Auxiliar logistico', NULL, TRUE, '2022-03-20'),
-- Empresas legitimas (empleados normales)
(26, 16, 'Docente', NULL, TRUE, '2019-08-01'),
(27, 17, 'Cajero', NULL, TRUE, '2021-02-15'),
(31, 18, 'Asistente de credito', NULL, TRUE, '2020-09-01'),
(36, 19, 'Farmaceutico', NULL, TRUE, '2022-04-10'),
(41, 20, 'Ejecutiva de atencion', NULL, TRUE, '2021-11-20'),
-- Empleados adicionales
(28, 8, 'Repartidor', NULL, TRUE, '2022-05-01'),
(29, 9, 'Obrero agricola', NULL, TRUE, '2021-03-15'),
(33, 11, 'Recepcionista', NULL, TRUE, '2022-08-10'),
(34, 12, 'Taxista', NULL, TRUE, '2020-12-01'),
(37, 13, 'Mesero', NULL, FALSE, '2021-06-15'),
(38, 14, 'Vendedor', NULL, TRUE, '2022-01-20'),
(42, 15, 'Enfermera', NULL, TRUE, '2021-09-01'),
(46, 16, 'Profesor adjunto', NULL, TRUE, '2022-02-15'),
(47, 17, 'Supervisor de piso', NULL, TRUE, '2020-07-01'),
(48, 18, 'Analista de riesgos', NULL, TRUE, '2021-04-10');

-- =====================================================
-- 5 INVESTIGACIONES ACTIVAS
-- =====================================================
INSERT INTO investigaciones (numero_expediente, titulo, descripcion, estado, id_analista, id_caso_relacionado, nivel_clasificacion, analisis_ia, puntuacion_riesgo_ia) VALUES
('EXP-2024-001', 'Analisis Red Villacis-Zambrano', 'Investigacion de la estructura y operaciones de la red criminal liderada por Roberto Villacis y Miguel Zambrano', 'EN_ANALISIS', 3, 1, 'SECRETO', 'La red criminal presenta una estructura jerarquica bien definida con Villacis como cabeza visible y Zambrano como operador principal. Se identifican multiples capas de proteccion mediante empresas fachada y relaciones financieras complejas. Recomendacion: investigar flujos bancarios internacionales.', 92),
('EXP-2024-002', 'Esquema Lavado Constructora Horizonte', 'Analisis del esquema de lavado de dinero mediante la constructora Horizonte Azul y empresas relacionadas', 'EN_ANALISIS', 3, 2, 'CONFIDENCIAL', 'El esquema utiliza sobrefacturacion de proyectos de construccion para introducir fondos ilicitos al sistema financiero. Se detectan transacciones sospechosas por mas de 5 millones de dolares en los ultimos 2 anos.', 85),
('EXP-2024-003', 'Identificacion Red Vehiculos Robados', 'Investigacion para identificar a los responsables de la red de robo de vehiculos', 'ABIERTA', 3, 3, 'INTERNO', NULL, NULL),
('EXP-2024-004', 'Perfilacion Victimas Secuestro Express', 'Analisis de patrones y perfilacion de los responsables de secuestros express en Samborondon', 'EN_ANALISIS', 2, 9, 'CONFIDENCIAL', 'Los secuestros siguen un patron claro: victimas de alto poder adquisitivo, horarios nocturnos, vehiculos de alta gama. Se identifican al menos 2 vehiculos recurrentes en vigilancia previa.', 78),
('EXP-2024-005', 'Trazabilidad Narcotrafico Maritimo', 'Rastreo de rutas y conexiones del narcotrafico via maritima desde Puerto Bolivar', 'ABIERTA', 2, 12, 'SECRETO', NULL, NULL);

-- Objetivos de investigaciones
INSERT INTO investigacion_objetivos (id_investigacion, tipo_objetivo, id_persona, id_empresa, notas, es_principal) VALUES
(1, 'PERSONA', 1, NULL, 'Objetivo principal - Cabecilla', TRUE),
(1, 'PERSONA', 2, NULL, 'Segundo al mando', FALSE),
(1, 'PERSONA', 4, NULL, 'Operador zona norte', FALSE),
(1, 'PERSONA', 5, NULL, 'Logistica', FALSE),
(1, 'EMPRESA', NULL, 2, 'Empresa de transporte fachada', FALSE),
(2, 'PERSONA', 7, NULL, 'Cabeza visible empresas', TRUE),
(2, 'PERSONA', 3, NULL, 'Contador del esquema', FALSE),
(2, 'PERSONA', 8, NULL, 'Socia de empresas', FALSE),
(2, 'EMPRESA', NULL, 1, 'Empresa fachada principal', FALSE),
(2, 'EMPRESA', NULL, 5, 'Constructora investigada', FALSE),
(3, 'PERSONA', 18, NULL, 'Sospechoso principal', TRUE),
(3, 'PERSONA', 24, NULL, 'Posible complice', FALSE),
(4, 'PERSONA', 2, NULL, 'Patron similar a operaciones', TRUE),
(4, 'PERSONA', 11, NULL, 'Conductor identificado', FALSE),
(5, 'PERSONA', 4, NULL, 'Conexion zona costera', TRUE),
(5, 'EMPRESA', NULL, 4, 'Empresa pesquera sospechosa', FALSE);

-- Linea de tiempo de investigaciones
INSERT INTO linea_tiempo (id_investigacion, fecha_evento, titulo_evento, descripcion, tipo, fuente, importancia) VALUES
(1, '2021-03-15 08:00:00', 'Inicio de investigacion', 'Se abre investigacion por denuncia anonima', 'HALLAZGO', 'Denuncia', 'ALTA'),
(1, '2021-04-20 14:30:00', 'Interceptacion telefonica autorizada', 'Juez autoriza interceptacion de 5 lineas telefonicas', 'HALLAZGO', 'Orden judicial', 'CRITICA'),
(1, '2021-06-10 09:15:00', 'Identificacion de estructura', 'Se identifica jerarquia de la organizacion', 'HALLAZGO', 'Analisis de inteligencia', 'ALTA'),
(1, '2021-08-05 16:45:00', 'Decomiso de vehiculo', 'Vehiculo con compartimento secreto decomisado', 'INCIDENTE', 'Operativo policial', 'MEDIA'),
(1, '2022-01-15 11:00:00', 'Detencion de operadores', 'Detenidos 3 operadores de nivel medio', 'INCIDENTE', 'Operativo', 'ALTA'),
(2, '2021-06-20 10:00:00', 'Denuncia UAF', 'Unidad de Analisis Financiero reporta operaciones sospechosas', 'HALLAZGO', 'UAF', 'CRITICA'),
(2, '2021-09-15 14:00:00', 'Analisis de flujos', 'Identificados flujos por $2M sin justificacion', 'HALLAZGO', 'Analisis financiero', 'ALTA'),
(2, '2022-03-10 09:30:00', 'Allanamiento oficinas', 'Allanamiento de oficinas de Constructora Horizonte', 'INCIDENTE', 'Operativo fiscal', 'CRITICA'),
(2, '2022-06-22 16:00:00', 'Incautacion documentos', 'Incautados 500 documentos y 3 computadoras', 'HALLAZGO', 'Allanamiento', 'ALTA'),
(4, '2023-06-22 22:30:00', 'Primer secuestro reportado', 'Victima liberada tras pago de $5000', 'INCIDENTE', 'Denuncia victima', 'CRITICA'),
(4, '2023-07-15 21:00:00', 'Segundo secuestro', 'Patron similar al primero', 'INCIDENTE', 'Denuncia', 'CRITICA'),
(4, '2023-08-20 23:15:00', 'Tercer secuestro', 'Victima identifica vehiculo negro', 'INCIDENTE', 'Denuncia', 'ALTA'),
(4, '2023-10-05 10:00:00', 'Analisis de camaras', 'Identificado vehiculo en 2 de 3 casos', 'HALLAZGO', 'Camaras de seguridad', 'ALTA');

-- Evidencias
INSERT INTO evidencias (id_caso, tipo, descripcion, referencia, ubicacion, fecha_recoleccion, recolectado_por) VALUES
(1, 'HUELLA', 'Huella encontrada en paquete decomisado', 'HD-0026-Z', 'Bodega de evidencias Esmeraldas', '2021-05-20', 'Perito Lopez'),
(1, 'ADN', 'Muestra de sangre en vehiculo', 'ADN-0001-A', 'Laboratorio Nacional', '2021-04-15', 'Dra. Mora'),
(1, 'DOCUMENTO', 'Registros de embarque falsificados', 'DOC-001-2021', 'Fiscalia Esmeraldas', '2021-06-10', 'Fiscal Mendoza'),
(2, 'DOCUMENTO', 'Estados financieros alterados', 'DOC-002-2021', 'Fiscalia Guayaquil', '2021-08-25', 'Fiscal Alvarado'),
(2, 'DIGITAL', 'Disco duro con registros contables', 'DIG-001-2022', 'Laboratorio informatico', '2022-03-10', 'Perito informatico'),
(3, 'HUELLA', 'Huella en vehiculo robado recuperado', 'HD-0028-B', 'Bodega evidencias Quito', '2022-02-15', 'Perito Sanchez'),
(7, 'HUELLA', 'Huellas en escena del crimen', 'HD-0029-C, HD-0030-D', 'Bodega evidencias Duran', '2023-02-18', 'Perito Gonzalez'),
(7, 'ADN', 'Muestras de sangre multiple', 'ADN-0021-U, ADN-0022-V', 'Laboratorio Nacional', '2023-02-19', 'Dr. Perez'),
(9, 'ADN', 'Muestra en vehiculo de secuestro', 'ADN-0024-X', 'Laboratorio Criminalistica', '2023-08-21', 'Dra. Mora'),
(5, 'ADN', 'Muestra biologica escena', 'ADN-0023-W', 'Laboratorio Nacional', '2022-05-15', 'Dr. Gomez');

-- =====================================================
-- NOTA LEGAL FINAL
-- =====================================================
-- TODOS LOS DATOS EN ESTE ARCHIVO SON COMPLETAMENTE FICTICIOS
-- Creados unicamente para propositos de demostracion tecnica y academica
-- Cualquier similitud con personas, empresas o eventos reales es pura coincidencia
-- Este sistema fue desarrollado con fines educativos
-- =====================================================
