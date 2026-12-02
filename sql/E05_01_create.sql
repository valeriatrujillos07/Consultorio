-- 1. Categorías del personal
CREATE TABLE staff_categories (
    staff_category_code VARCHAR(10) PRIMARY KEY,
    staff_category_description VARCHAR(100) NOT NULL
);

-- 2. Roles del personal
CREATE TABLE roles (
    role_code VARCHAR(10) PRIMARY KEY,
    role_description VARCHAR(100) NOT NULL
);

-- 3. Componentes del expediente clínico
CREATE TABLE records_components (
    component_code VARCHAR(10) PRIMARY KEY,
    component_description VARCHAR(100) NOT NULL
);

-- 4. Códigos de estado de citas
CREATE TABLE appointment_status_codes (
    appointment_status_code VARCHAR(10) PRIMARY KEY,
    appointment_status_description VARCHAR(100) NOT NULL
);

-- 5. Personal médico y administrativo
CREATE TABLE staff (
    staff_id SERIAL PRIMARY KEY,
    staff_category_code VARCHAR(10) NOT NULL,
    role_code VARCHAR(10) NOT NULL,
    gender CHAR(1),
    staff_first_name VARCHAR(50) NOT NULL,
    staff_middle_name VARCHAR(50),
    staff_last_name VARCHAR(50) NOT NULL,
    staff_qualifications VARCHAR(200),
    staff_birth_date DATE,
    other_staff_details VARCHAR(255),

    -- Restricciones de dominio
    CONSTRAINT chk_staff_gender CHECK (gender IN ('M', 'F', 'O')),
    CONSTRAINT chk_staff_birth_date CHECK (staff_birth_date < CURRENT_DATE),

    -- Integridad referencial
    CONSTRAINT fk_staff_category FOREIGN KEY (staff_category_code)
        REFERENCES staff_categories (staff_category_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_staff_role FOREIGN KEY (role_code)
        REFERENCES roles (role_code)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 6. Pacientes
CREATE TABLE patient (
    patient_id SERIAL PRIMARY KEY,
    comanaged_yn BOOLEAN NOT NULL DEFAULT FALSE,
    nhs_number VARCHAR(15) NOT NULL,
    gender CHAR(1),
    date_of_birth DATE NOT NULL,
    patient_name VARCHAR(100) NOT NULL,
    patient_address VARCHAR(255),
    height DECIMAL(5,2),
    weight DECIMAL(5,2),
    other_patient_details VARCHAR(255),

    -- Restricciones de unicidad y dominio
    CONSTRAINT uq_patient_nhs_number UNIQUE (nhs_number),
    CONSTRAINT chk_patient_gender CHECK (gender IN ('M', 'F', 'O')),
    CONSTRAINT chk_patient_dob CHECK (date_of_birth <= CURRENT_DATE),
    CONSTRAINT chk_patient_height CHECK (height > 0 AND height <= 300.00),
    CONSTRAINT chk_patient_weight CHECK (weight > 0 AND weight <= 500.00)
);

-- 7. Asociaciones entre personal y pacientes (activas e históricas)
CREATE TABLE staff_patient_associations (
    association_id SERIAL PRIMARY KEY,
    patient_id INT NOT NULL,
    staff_id INT NOT NULL,
    association_start_date DATE NOT NULL DEFAULT CURRENT_DATE,
    association_end_date DATE,
    association_details VARCHAR(255),

    -- Restricciones de dominio
    CONSTRAINT chk_association_dates CHECK (
        association_end_date IS NULL OR association_end_date >= association_start_date
    ),

    -- Integridad referencial
    CONSTRAINT fk_assoc_patient FOREIGN KEY (patient_id)
        REFERENCES patient (patient_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_assoc_staff FOREIGN KEY (staff_id)
        REFERENCES staff (staff_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 8. Registros del expediente clínico electrónico
CREATE TABLE patient_records (
    patient_record_id SERIAL PRIMARY KEY,
    patient_id INT NOT NULL,
    component_code VARCHAR(10) NOT NULL,
    updated_by_staff_id INT NOT NULL,
    update_date DATE NOT NULL DEFAULT CURRENT_DATE,
    patient_record_component_details TEXT NOT NULL,

    -- Integridad referencial
    CONSTRAINT fk_record_patient FOREIGN KEY (patient_id)
        REFERENCES patient (patient_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_record_component FOREIGN KEY (component_code)
        REFERENCES records_components (component_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_record_staff FOREIGN KEY (updated_by_staff_id)
        REFERENCES staff (staff_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 9. Citas clínicas
CREATE TABLE appointments (
    appointment_id SERIAL PRIMARY KEY,
    appointment_status_code VARCHAR(10) NOT NULL DEFAULT 'PROG',
    patient_id INT NOT NULL,
    staff_id INT NOT NULL,
    appointment_datetime TIMESTAMP NOT NULL,
    appointment_end_datetime TIMESTAMP,
    appointment_details VARCHAR(255),

    -- Restricciones de dominio
    CONSTRAINT chk_appointment_times CHECK (
        appointment_end_datetime IS NULL OR appointment_end_datetime > appointment_datetime
    ),

    -- Integridad referencial
    CONSTRAINT fk_appt_status FOREIGN KEY (appointment_status_code)
        REFERENCES appointment_status_codes (appointment_status_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id)
        REFERENCES patient (patient_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_appt_staff FOREIGN KEY (staff_id)
        REFERENCES staff (staff_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);