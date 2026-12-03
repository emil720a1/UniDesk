PRAGMA foreign_keys = ON;

CREATE TABLE faculty (
    id INTEGER PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE "group" (
    id INTEGER PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE,
    faculty_id INTEGER NOT NULL,
    admission_year INTEGER NOT NULL CHECK (admission_year BETWEEN 1900 AND 2100),
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE RESTRICT
);

CREATE TABLE student (
    id INTEGER PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    record_number VARCHAR(30) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    group_id INTEGER NOT NULL,
    FOREIGN KEY (group_id) REFERENCES "group"(id) ON DELETE RESTRICT
);

CREATE TABLE teacher (
    id INTEGER PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    faculty_id INTEGER NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE RESTRICT
);

CREATE TABLE course (
    id INTEGER PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    credits INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 60),
    control_type VARCHAR(20) CHECK (control_type IS NULL OR control_type IN ('Екзамен', 'Залік')),
    teacher_id INTEGER NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teacher(id) ON DELETE RESTRICT
);

CREATE TABLE enrollment (
    id INTEGER PRIMARY KEY,
    student_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    grade INTEGER CHECK (grade IS NULL OR grade BETWEEN 0 AND 100),
    grade_date DATE,
    UNIQUE (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE RESTRICT,
    FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE RESTRICT
);

CREATE INDEX ix_group_faculty_id ON "group"(faculty_id);
CREATE INDEX ix_student_group_id ON student(group_id);
CREATE INDEX ix_student_full_name ON student(full_name);
CREATE INDEX ix_teacher_faculty_id ON teacher(faculty_id);
CREATE INDEX ix_course_teacher_id ON course(teacher_id);
CREATE INDEX ix_enrollment_course_id ON enrollment(course_id);
CREATE INDEX ix_enrollment_grade ON enrollment(grade);
