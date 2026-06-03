-- Run this script while connected to the CatalogDb database.
-- If CatalogDb does not exist yet, create it first:
-- CREATE DATABASE "CatalogDb";

BEGIN;

DROP TABLE IF EXISTS grades CASCADE;
DROP TABLE IF EXISTS discipline_student CASCADE;
DROP TABLE IF EXISTS discipline_teacher CASCADE;
DROP TABLE IF EXISTS students CASCADE;
DROP TABLE IF EXISTS teachers CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS disciplines CASCADE;
DROP TABLE IF EXISTS faculties CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

CREATE TABLE roles (
    role_id SERIAL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE faculties (
    faculty_id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE disciplines (
    discipline_id SERIAL PRIMARY KEY,
    faculty_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    credits INT NOT NULL CHECK (credits > 0 AND credits <= 6),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_disciplines_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE CASCADE
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    role_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT
);

CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    faculty_id INT,
    enrollment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_students_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE SET NULL
);

CREATE TABLE teachers (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    faculty_id INT,
    title VARCHAR(100),
    specialization VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_teachers_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_teachers_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE SET NULL
);

CREATE TABLE discipline_teacher (
    id SERIAL PRIMARY KEY,
    discipline_id INT NOT NULL,
    teacher_id INT NOT NULL,
    semester INT NOT NULL CHECK (semester BETWEEN 1 AND 8),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (discipline_id, teacher_id),
    CONSTRAINT fk_discipline_teacher_discipline
        FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE CASCADE,
    CONSTRAINT fk_discipline_teacher_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
);

CREATE TABLE discipline_student (
    id SERIAL PRIMARY KEY,
    discipline_id INT NOT NULL,
    student_id INT NOT NULL,
    semester INT NOT NULL CHECK (semester BETWEEN 1 AND 8),
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (discipline_id, student_id),
    CONSTRAINT fk_discipline_student_discipline
        FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE CASCADE,
    CONSTRAINT fk_discipline_student_student
        FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE grades (
    id SERIAL PRIMARY KEY,
    discipline_id INT NOT NULL,
    student_id INT NOT NULL,
    teacher_id INT NOT NULL,
    grade INT NOT NULL CHECK (grade BETWEEN 1 AND 10),
    description VARCHAR(255),
    graded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (discipline_id, student_id),
    CONSTRAINT fk_grades_discipline
        FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE RESTRICT,
    CONSTRAINT fk_grades_student
        FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_grades_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT
);

INSERT INTO roles (role_id, role_name) VALUES
    (1, 'Student'),
    (2, 'Teacher'),
    (3, 'Admin');

INSERT INTO faculties (faculty_id, name, description) VALUES
    (1, 'Informatica', 'Facultatea de Matematica si Informatica'),
    (2, 'Fizica', 'Facultatea de Fizica'),
    (3, 'Matematica', 'Facultatea de Matematica Pura');

INSERT INTO disciplines (discipline_id, faculty_id, name, code, credits, description) VALUES
    (1, 1, 'Programare C', 'INF101', 5, 'Introducere in programare folosind limbajul C'),
    (2, 1, 'Baze de Date', 'INF201', 5, 'Modelare relationala si SQL'),
    (3, 2, 'Mecanica', 'FIZ101', 5, 'Notiuni de mecanica clasica'),
    (4, 2, 'Electromagnetism', 'FIZ201', 5, 'Campuri electrice si magnetice'),
    (5, 3, 'Algebra Liniara', 'MAT101', 5, 'Vectori, matrici si transformari liniare');

INSERT INTO users (id, name, email, password, is_admin, role_id) VALUES
    (1, 'Admin Main', 'admin@gmail.com', '123', TRUE, 3),
    (2, 'Matei Popescu', 'matei@student.com', '123', FALSE, 1),
    (3, 'Ana Ionescu', 'ana@student.com', '123', FALSE, 1),
    (4, 'Vlad Marinescu', 'vlad@student.com', '123', FALSE, 1),
    (5, 'Ioana Dumitrescu', 'ioana@student.com', '123', FALSE, 1),
    (6, 'Radu Georgescu', 'radu@student.com', '123', FALSE, 1),
    (7, 'Profesor Informatica', 'prof.info@gmail.com', '123', FALSE, 2),
    (8, 'Profesor Fizica', 'prof.fizica@gmail.com', '123', FALSE, 2),
    (9, 'Profesor Matematica', 'prof.mate@gmail.com', '123', FALSE, 2);

INSERT INTO students (id, user_id, faculty_id) VALUES
    (1, 2, 1),
    (2, 3, 1),
    (3, 4, 2),
    (4, 5, 2),
    (5, 6, 3);

INSERT INTO teachers (id, user_id, faculty_id, title, specialization) VALUES
    (1, 7, 1, 'Profesor', 'Informatica'),
    (2, 8, 2, 'Profesor', 'Fizica'),
    (3, 9, 3, 'Profesor', 'Matematica');

INSERT INTO discipline_teacher (id, discipline_id, teacher_id, semester) VALUES
    (1, 1, 1, 1),
    (2, 2, 1, 1),
    (3, 3, 2, 1),
    (4, 4, 2, 1),
    (5, 5, 3, 1);

INSERT INTO discipline_student (id, discipline_id, student_id, semester) VALUES
    (1, 1, 1, 1),
    (2, 2, 1, 1),
    (3, 1, 2, 1),
    (4, 2, 2, 1),
    (5, 3, 3, 1),
    (6, 4, 3, 1),
    (7, 3, 4, 1),
    (8, 4, 4, 1),
    (9, 5, 5, 1),
    (10, 2, 5, 1);

INSERT INTO grades (id, discipline_id, student_id, teacher_id, grade, description) VALUES
    (1, 1, 1, 1, 10, 'Evaluare finala'),
    (2, 2, 1, 1, 9, 'Proiect SQL'),
    (3, 1, 2, 1, 8, 'Evaluare finala'),
    (4, 2, 2, 1, 7, 'Test practic'),
    (5, 3, 3, 2, 9, 'Evaluare finala'),
    (6, 4, 3, 2, 8, 'Laborator'),
    (7, 3, 4, 2, 7, 'Evaluare finala'),
    (8, 4, 4, 2, 9, 'Referat'),
    (9, 5, 5, 3, 10, 'Evaluare finala'),
    (10, 2, 5, 1, 8, 'Test practic');

SELECT setval('roles_role_id_seq', (SELECT MAX(role_id) FROM roles));
SELECT setval('faculties_faculty_id_seq', (SELECT MAX(faculty_id) FROM faculties));
SELECT setval('disciplines_discipline_id_seq', (SELECT MAX(discipline_id) FROM disciplines));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('students_id_seq', (SELECT MAX(id) FROM students));
SELECT setval('teachers_id_seq', (SELECT MAX(id) FROM teachers));
SELECT setval('discipline_teacher_id_seq', (SELECT MAX(id) FROM discipline_teacher));
SELECT setval('discipline_student_id_seq', (SELECT MAX(id) FROM discipline_student));
SELECT setval('grades_id_seq', (SELECT MAX(id) FROM grades));

COMMIT;
