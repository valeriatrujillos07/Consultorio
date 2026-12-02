
-- 1. Categorías del personal
INSERT INTO staff_categories (staff_category_code, staff_category_description) VALUES
('MED', 'Personal Médico'),
('ENF', 'Personal de Enfermería'),
('ADM', 'Personal Administrativo'),
('ESP', 'Médico Especialista');

-- 2. Roles del personal
INSERT INTO roles (role_code, role_description) VALUES
('DOC_GEN', 'Médico General'),
('PEDIAT', 'Pediatra'),
('CARDIO', 'Cardiólogo'),
('ENF_JEF', 'Enfermero(a) Jefe'),
('RECEP', 'Recepcionista y Agenda');

-- 3. Componentes del expediente clínico
INSERT INTO records_components (component_code, component_description) VALUES
('SIGNOS', 'Signos Vitales y Somatometría'),
('DIAG', 'Diagnóstico Clínico'),
('RECETA', 'Tratamiento y Prescripción Médica'),
('ALERG', 'Alergias y Antecedentes'),
('LAB', 'Resultados de Laboratorio');

-- 4. Códigos de estado de las citas
INSERT INTO appointment_status_codes (appointment_status_code, appointment_status_description) VALUES
('PROG', 'Programada'),
('CONF', 'Confirmada'),
('COMP', 'Completada'),
('CANC', 'Cancelada'),
('NO_ASIS', 'Paciente No Asistió');

-- 5. Personal (IDs autogenerados: 1 al 5)
INSERT INTO staff (
    staff_category_code, role_code, gender, staff_first_name, staff_middle_name,
    staff_last_name, staff_qualifications, staff_birth_date, other_staff_details
) VALUES
('MED', 'DOC_GEN', 'M', 'Carlos', 'Alberto', 'Mendoza Ríos', 'Médico Cirujano - Céd. 4589123', '1982-04-15', 'Consultorio 1 - Turno Matutino'),
('ESP', 'CARDIO', 'F', 'Elena', 'Beatriz', 'Valenzuela Soto', 'Especialista en Cardiología - Céd. 6712390', '1979-09-22', 'Consultorio 2 - Lunes a Viernes'),
('ESP', 'PEDIAT', 'M', 'Javier', NULL, 'Salazar Ortega', 'Especialista en Pediatría - Céd. 5890124', '1985-11-03', 'Consultorio 3 - Atención Infantil'),
('ENF', 'ENF_JEF', 'F', 'Mariana', 'Lucía', 'Castillo Navarro', 'Lic. en Enfermería - Céd. 7812345', '1991-02-18', 'Área de Triage y Somatometría'),
('ADM', 'RECEP', 'F', 'Sofía', NULL, 'Gutiérrez Paredes', 'Técnico en Administración de Salud', '1996-07-30', 'Módulo de Recepción Principal');

-- 6. Pacientes (IDs autogenerados: 1 al 5)
INSERT INTO patient (
    comanaged_yn, nhs_number, gender, date_of_birth, patient_name,
    patient_address, height, weight, other_patient_details
) VALUES
(FALSE, 'NSS-1004589201', 'M', '1990-05-12', 'Alejandro Morales Vega', 'Av. Reforma 412, Col. Centro', 176.50, 81.20, 'Sin antecedentes crónicos relevantes'),
(TRUE,  'NSS-1004589202', 'F', '1968-11-28', 'Rosa María Delgado Ruiz', 'Calle Pino 89, Col. Jardines', 158.00, 67.50, 'Hipertensión arterial controlada; seguimiento conjunto'),
(FALSE, 'NSS-1004589203', 'M', '2018-03-14', 'Mateo Domínguez Herrera', 'Blvd. Morelos 1020, Residencial Norte', 118.00, 22.40, 'Control de niño sano y esquema de vacunación'),
(TRUE,  'NSS-1004589204', 'F', '1984-08-09', 'Fernanda Lizárraga Cruz', 'Calle Robles 234, Col. Valle', 165.00, 62.00, 'Alérgica a la penicilina'),
(FALSE, 'NSS-1004589205', 'M', '1975-01-25', 'Roberto Carlos Ibarra León', 'Privada del Sol 15, Col. Mirador', 180.00, 92.80, 'Chequeo preventivo anual');

-- 7. Asociaciones Personal - Paciente
INSERT INTO staff_patient_associations (
    patient_id, staff_id, association_start_date, association_end_date, association_details
) VALUES
(1, 1, '2025-06-10', NULL, 'Médico de cabecera asignado'),
(2, 1, '2024-03-01', NULL, 'Control general mensual'),
(2, 2, '2025-01-15', NULL, 'Co-manejo cardiológico por hipertensión'),
(3, 3, '2023-09-20', NULL, 'Seguimiento pediátrico continuo'),
(4, 1, '2024-05-01', '2025-12-20', 'Atención primaria previa antes de derivación'),
(4, 2, '2026-01-10', NULL, 'Evaluación cardiovascular actual');

-- 8. Registros del Expediente Clínico
INSERT INTO patient_records (
    patient_id, component_code, updated_by_staff_id, update_date, patient_record_component_details
) VALUES
(1, 'SIGNOS', 4, '2026-11-10', 'TA: 118/76 mmHg, FC: 72 lpm, Temp: 36.6 °C, SatO2: 99%'),
(1, 'DIAG',   1, '2026-11-10', 'Faringitis aguda viral sin complicaciones bacterianas.'),
(1, 'RECETA', 1, '2026-11-10', 'Paracetamol 500 mg cada 8 horas por 4 días e hidratación oral.'),
(2, 'SIGNOS', 4, '2026-11-12', 'TA: 132/84 mmHg, FC: 78 lpm, Temp: 36.5 °C, Peso: 67.5 kg'),
(2, 'DIAG',   2, '2026-11-12', 'Hipertensión arterial sistémica estadio 1 en control farmacológico.'),
(4, 'ALERG',  1, '2026-01-10', 'Reacción cutánea severa documentada ante Penicilina y derivados.');

-- 9. Citas Clínicas
INSERT INTO appointments (
    appointment_status_code, patient_id, staff_id, appointment_datetime, appointment_end_datetime, appointment_details
) VALUES
('COMP', 1, 1, '2026-11-10 09:00:00', '2026-11-10 09:30:00', 'Consulta general por dolor de garganta'),
('COMP', 2, 2, '2026-11-12 10:30:00', '2026-11-12 11:15:00', 'Revisión cardiológica y ajuste de antihipertensivo'),
('CONF', 3, 3, '2026-11-20 11:00:00', '2026-11-20 11:30:00', 'Control pediátrico semestral'),
('PROG', 4, 2, '2026-11-22 12:00:00', '2026-11-22 12:45:00', 'Interpretación de electrocardiograma'),
('CANC', 5, 1, '2026-11-15 16:00:00', '2026-11-15 16:30:00', 'Cancelada por el paciente por motivos laborales');