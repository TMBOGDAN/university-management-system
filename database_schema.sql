DROP TABLE IF EXISTS grades CASCADE;
DROP TABLE IF EXISTS discipline_student CASCADE;
DROP TABLE IF EXISTS discipline_teacher CASCADE;
DROP TABLE IF EXISTS students CASCADE;
DROP TABLE IF EXISTS teachers CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS disciplines CASCADE;
DROP TABLE IF EXISTS faculties CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

-- Creare tabele
CREATE TABLE roles (
role_id SERIAL PRIMARY KEY,
role_name VARCHAR(50) NOT NULL UNIQUE,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE faculties (
faculty_id SERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL UNIQUE,
description TEXT,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE disciplines (
discipline_id SERIAL PRIMARY KEY,
faculty_id INT NOT NULL,
name VARCHAR(255) NOT NULL,
code VARCHAR(50) NOT NULL UNIQUE,
credits INT NOT NULL CHECK (credits > 0),
description TEXT,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE CASCADE

);
CREATE TABLE users (
id SERIAL PRIMARY KEY,
name VARCHAR(255) NOT NULL,
email VARCHAR(255) UNIQUE NOT NULL,
password VARCHAR(255) NOT NULL,
is_admin BOOLEAN DEFAULT FALSE,
role_id INT NOT NULL,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT
);
CREATE TABLE students (
id SERIAL PRIMARY KEY,
user_id INT NOT NULL UNIQUE,
faculty_id INT,
enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE SET NULL
);
CREATE TABLE teachers (
id SERIAL PRIMARY KEY,
user_id INT NOT NULL UNIQUE,
faculty_id INT,
title VARCHAR(100),
specialization VARCHAR(255),
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
FOREIGN KEY (faculty_id) REFERENCES faculties(faculty_id) ON DELETE SET NULL
);
CREATE TABLE discipline_teacher (
id SERIAL PRIMARY KEY,
discipline_id INT NOT NULL,
teacher_id INT NOT NULL,
semester INT NOT NULL CHECK (semester >= 1 AND semester <= 8),
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
UNIQUE(discipline_id, teacher_id),
FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE
CASCADE,
FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
);

CREATE TABLE discipline_student (
id SERIAL PRIMARY KEY,
discipline_id INT NOT NULL,
student_id INT NOT NULL,
semester INT NOT NULL CHECK (semester >= 1 AND semester <= 8),
enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
UNIQUE(discipline_id, student_id),
FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE
CASCADE,
FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);
CREATE TABLE grades (
id SERIAL PRIMARY KEY,
discipline_id INT NOT NULL,
student_id INT NOT NULL,
teacher_id INT NOT NULL,
grade INT NOT NULL CHECK (grade >= 1 AND grade <= 10),
description VARCHAR(255),
graded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
UNIQUE(discipline_id, student_id),
FOREIGN KEY (discipline_id) REFERENCES disciplines(discipline_id) ON DELETE
RESTRICT,
FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT
);

2. Inserare Date (Seed)
-- 1. Roluri
INSERT INTO roles (role_name) VALUES ('Student'), ('Teacher'), ('Admin');
-- 2. Facultati
INSERT INTO faculties (name, description) VALUES
('Informatica', 'Facultatea de Matematica si Informatica'),
('Fizica', 'Facultatea de Fizica'),
('Matematica', 'Facultatea de Matematica Pura');
-- 3. Discipline
INSERT INTO disciplines (faculty_id, name, code, credits) VALUES
(1, 'Programare C', 'INF101', 5),
(1, 'Baze de Date', 'INF201', 5),
(1, 'Structuri de Date', 'INF301', 5),

(2, 'Mecanica Cuantica', 'FIZ101', 6),
(2, 'Electromagnetism', 'FIZ201', 5),
(3, 'Algebra Liniara', 'MAT101', 5),
(3, 'Analiza Matematica', 'MAT201', 5);
-- 4. Utilizatori
INSERT INTO users (name, email, password, is_admin, role_id) VALUES
('Admin Main', 'admin@gmail.com', '123', true, 3),
('Admin Secondary', 'admin@test.com', 'admin', true, 3),
('Matei', 'stud1@gmail.com', '123', false, 1),
('Student 2', 'stud2@gmail.com', '123', false, 1),
('Student 3', 'stud3@gmail.com', '123', false, 1),
('Student 4', 'stud4@gmail.com', '123', false, 1),
('Student 5', 'stud5@gmail.com', '123', false, 1),
('Student 6', 'stud6@gmail.com', '123', false, 1),
('Student 7', 'stud7@gmail.com', '123', false, 1),
('Student 8', 'stud8@gmail.com', '123', false, 1),
('Student 9', 'stud9@gmail.com', '123', false, 1),
('Profesor 1', 'prof1@gmail.com', '123', false, 2),
('Profesor 2', 'prof2@gmail.com', '123', false, 2),
('Profesor 3', 'prof3@gmail.com', '123', false, 2),
('Profesor 4', 'prof4@gmail.com', '123', false, 2),
('Profesor 5', 'prof5@gmail.com', '123', false, 2);
-- 5. Profesori (Legatura cu Users)
INSERT INTO teachers (user_id, faculty_id, title)
SELECT id, 1, 'Profesor' FROM users WHERE email IN ('prof1@gmail.com',
'prof2@gmail.com');
INSERT INTO teachers (user_id, faculty_id, title)
SELECT id, 2, 'Profesor' FROM users WHERE email IN ('prof3@gmail.com',
'prof4@gmail.com');
INSERT INTO teachers (user_id, faculty_id, title)
SELECT id, 3, 'Profesor' FROM users WHERE email IN ('prof5@gmail.com');
-- 6. Studenti (Legatura cu Users)
INSERT INTO students (user_id, faculty_id)
SELECT id, 1 FROM users WHERE email IN ('tmateib@gmail.com', 'stud2@gmail.com',
'stud3@gmail.com', 'stud9@gmail.com');
INSERT INTO students (user_id, faculty_id)
SELECT id, 2 FROM users WHERE email IN ('stud4@gmail.com', 'stud5@gmail.com',
'stud6@gmail.com');
INSERT INTO students (user_id, faculty_id)
SELECT id, 3 FROM users WHERE email IN ('stud7@gmail.com', 'stud8@gmail.com');
-- 7. Discipline_Teacher
INSERT INTO discipline_teacher (discipline_id, teacher_id, semester) VALUES
(1, 1, 1), (2, 1, 1), (3, 1, 1),
(1, 2, 1), (2, 2, 1), (3, 2, 1),

(4, 3, 1), (5, 3, 1),
(4, 4, 1), (5, 4, 1),
(6, 5, 1), (7, 5, 1);
-- 8. Discipline_Student
INSERT INTO discipline_student (discipline_id, student_id, semester) VALUES
(1, 1, 1), (2, 1, 1), (3, 1, 1),
(1, 2, 1), (2, 2, 1), (3, 2, 1),
(1, 3, 1), (2, 3, 1), (3, 3, 1),
(1, 4, 1), (2, 4, 1), (3, 4, 1),
(4, 5, 1), (5, 5, 1),
(4, 6, 1), (5, 6, 1),
(4, 7, 1), (5, 7, 1),
(6, 8, 1), (7, 8, 1),
(6, 9, 1), (7, 9, 1);
-- 9. Grades
INSERT INTO grades (discipline_id, student_id, teacher_id, grade, description) VALUES
(3, 1, 1, 8, 'Evaluare finala'),
(2, 1, 1, 8, 'Evaluare finala'),
(1, 1, 1, 10, 'Evaluare finala'),
(3, 2, 1, 10, 'Evaluare finala'),
(2, 2, 1, 8, 'Evaluare finala'),
(1, 2, 1, 5, 'Evaluare finala'),
(3, 3, 1, 6, 'Evaluare finala'),
(2, 3, 1, 6, 'Evaluare finala'),
(1, 3, 1, 9, 'Evaluare finala'),
(1, 4, 1, 9, 'Evaluare parcurs'),
(2, 4, 1, 7, 'Examen partial'),
(5, 5, 3, 9, 'Evaluare finala'),
(4, 5, 3, 9, 'Evaluare finala'),
(5, 6, 3, 8, 'Evaluare finala'),
(4, 6, 3, 8, 'Evaluare finala'),
(7, 8, 5, 9, 'Evaluare finala'),
(6, 8, 5, 10, 'Evaluare finala');