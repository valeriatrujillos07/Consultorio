-- 03_test.sql
-- Pruebas de restricciones de integridad
-- Ejecutar DESPUÉS de 01_create.sql y 02_insert.sql en PostgreSQL.
-- Cada bloque provoca una operación inválida de forma controlada.
-- El error esperado se captura y se muestra como NOTICE, por lo que
-- el resto de las pruebas puede continuar.

-- 1. PRIMARY KEY: código de categoría duplicado
DO $$
BEGIN
    INSERT INTO staff_categories (staff_category_code, staff_category_description)
    VALUES ('MED', 'Categoría duplicada');

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió una PRIMARY KEY duplicada.';
EXCEPTION
    WHEN unique_violation THEN
        RAISE NOTICE 'OK: PRIMARY KEY impide códigos de categoría duplicados.';
END $$;

-- 2. UNIQUE: número NHS duplicado
DO $$
BEGIN
    INSERT INTO patient (
        comanaged_yn, nhs_number, gender, date_of_birth, patient_name
    ) VALUES (
        FALSE, 'NSS-1004589201', 'F', DATE '1995-04-10', 'Paciente duplicado'
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió un nhs_number duplicado.';
EXCEPTION
    WHEN unique_violation THEN
        RAISE NOTICE 'OK: UNIQUE impide números NHS duplicados.';
END $$;

-- 3. NOT NULL: nombre del paciente obligatorio
DO $$
BEGIN
    INSERT INTO patient (
        comanaged_yn, nhs_number, gender, date_of_birth, patient_name
    ) VALUES (
        FALSE, 'NSS-TEST-001', 'M', DATE '1995-04-10', NULL
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió patient_name NULL.';
EXCEPTION
    WHEN not_null_violation THEN
        RAISE NOTICE 'OK: NOT NULL exige el nombre del paciente.';
END $$;

-- 4. CHECK: género no permitido en personal
DO $$
BEGIN
    INSERT INTO staff (
        staff_category_code, role_code, gender, staff_first_name,
        staff_last_name, staff_birth_date
    ) VALUES (
        'MED', 'DOC_GEN', 'X', 'Prueba', 'Integridad', DATE '1990-01-01'
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió un género no válido.';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'OK: CHECK limita el género del personal a M, F u O.';
END $$;

-- 5. CHECK: fecha de nacimiento del personal no puede ser futura
DO $$
BEGIN
    INSERT INTO staff (
        staff_category_code, role_code, gender, staff_first_name,
        staff_last_name, staff_birth_date
    ) VALUES (
        'MED', 'DOC_GEN', 'M', 'Prueba', 'Fecha', CURRENT_DATE + 1
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió una fecha de nacimiento futura.';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'OK: CHECK impide fechas de nacimiento futuras del personal.';
END $$;

-- 6. FOREIGN KEY: categoría de personal inexistente
DO $$
BEGIN
    INSERT INTO staff (
        staff_category_code, role_code, gender, staff_first_name,
        staff_last_name, staff_birth_date
    ) VALUES (
        'NO_EXISTE', 'DOC_GEN', 'F', 'Prueba', 'LlaveForanea', DATE '1990-01-01'
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió una categoría inexistente.';
EXCEPTION
    WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: FOREIGN KEY exige una categoría de personal existente.';
END $$;

-- 7. CHECK: altura del paciente fuera del rango permitido
DO $$
BEGIN
    INSERT INTO patient (
        comanaged_yn, nhs_number, gender, date_of_birth,
        patient_name, height, weight
    ) VALUES (
        FALSE, 'NSS-TEST-002', 'M', DATE '1995-04-10',
        'Paciente de prueba', 350.00, 70.00
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió una altura fuera del rango.';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'OK: CHECK limita la altura del paciente a un valor mayor que 0 y hasta 300 cm.';
END $$;

-- 8. FOREIGN KEY: asociación con un paciente inexistente
DO $$
BEGIN
    INSERT INTO staff_patient_associations (
        patient_id, staff_id, association_start_date
    ) VALUES (
        999999, 1, CURRENT_DATE
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió asociar un paciente inexistente.';
EXCEPTION
    WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: FOREIGN KEY exige que el paciente asociado exista.';
END $$;

-- 9. CHECK: fecha final de asociación anterior a la fecha inicial
DO $$
BEGIN
    INSERT INTO staff_patient_associations (
        patient_id, staff_id, association_start_date, association_end_date
    ) VALUES (
        1, 1, DATE '2026-11-20', DATE '2026-11-19'
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió un rango de asociación inválido.';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'OK: CHECK impide que la fecha final de asociación sea anterior a la inicial.';
END $$;

-- 10. CHECK: hora de finalización de cita anterior a la de inicio
DO $$
BEGIN
    INSERT INTO appointments (
        appointment_status_code, patient_id, staff_id,
        appointment_datetime, appointment_end_datetime
    ) VALUES (
        'PROG', 1, 1, TIMESTAMP '2026-12-10 10:00:00',
        TIMESTAMP '2026-12-10 09:30:00'
    );

    RAISE EXCEPTION 'FALLO DE PRUEBA: se permitió una cita con horario inválido.';
EXCEPTION
    WHEN check_violation THEN
        RAISE NOTICE 'OK: CHECK exige que la hora final de la cita sea posterior a la inicial.';
END $$;

-- 11. Verificación final: mostrar los registros de prueba originales
SELECT 'staff_categories' AS tabla, COUNT(*) AS registros FROM staff_categories
UNION ALL
SELECT 'roles', COUNT(*) FROM roles
UNION ALL
SELECT 'staff', COUNT(*) FROM staff
UNION ALL
SELECT 'patient', COUNT(*) FROM patient
UNION ALL
SELECT 'appointments', COUNT(*) FROM appointments;

-- Si las pruebas fueron correctas, aparecerán mensajes NOTICE con "OK".
-- Los datos válidos de 02_insert.sql no se modifican con estas pruebas.
