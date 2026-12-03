PRAGMA foreign_keys = ON;

CREATE VIEW v_student_card AS
SELECT s.id AS student_id,
       s.full_name,
       s.record_number,
       s.email,
       g.name AS group_name,
       f.name AS faculty_name,
       ROUND(AVG(e.grade), 2) AS average_grade,
       COUNT(e.grade) AS assessed_courses,
       SUM(CASE WHEN e.grade < 60 THEN 1 ELSE 0 END) AS debts
FROM student s
JOIN "group" g ON g.id = s.group_id
JOIN faculty f ON f.id = g.faculty_id
LEFT JOIN enrollment e ON e.student_id = s.id
GROUP BY s.id, s.full_name, s.record_number, s.email, g.name, f.name;

CREATE VIEW v_group_success AS
SELECT g.id AS group_id,
       g.name AS group_name,
       f.name AS faculty_name,
       COUNT(DISTINCT s.id) AS students_count,
       ROUND(AVG(e.grade), 2) AS average_grade,
       SUM(CASE WHEN e.grade < 60 THEN 1 ELSE 0 END) AS debts
FROM "group" g
JOIN faculty f ON f.id = g.faculty_id
LEFT JOIN student s ON s.group_id = g.id
LEFT JOIN enrollment e ON e.student_id = s.id
GROUP BY g.id, g.name, f.name;

CREATE VIEW v_course_statistics AS
SELECT c.id AS course_id,
       c.name AS course_name,
       c.credits,
       t.full_name AS teacher_name,
       ROUND(AVG(e.grade), 2) AS average_grade,
       COUNT(e.grade) AS assessed_students
FROM course c
JOIN teacher t ON t.id = c.teacher_id
LEFT JOIN enrollment e ON e.course_id = c.id
GROUP BY c.id, c.name, c.credits, t.full_name;

CREATE VIEW v_academic_debts AS
SELECT s.full_name,
       s.record_number,
       g.name AS group_name,
       c.name AS course_name,
       e.grade,
       e.grade_date
FROM enrollment e
JOIN student s ON s.id = e.student_id
JOIN "group" g ON g.id = s.group_id
JOIN course c ON c.id = e.course_id
WHERE e.grade IS NOT NULL AND e.grade < 60;

CREATE TRIGGER trg_enrollment_grade_date_insert
AFTER INSERT ON enrollment
WHEN NEW.grade IS NOT NULL
BEGIN
    UPDATE enrollment
    SET grade_date = COALESCE(NEW.grade_date, date('now'))
    WHERE id = NEW.id;
END;

CREATE TRIGGER trg_enrollment_grade_date_update
AFTER UPDATE OF grade ON enrollment
WHEN NEW.grade IS NOT NULL AND NEW.grade IS NOT OLD.grade
BEGIN
    UPDATE enrollment
    SET grade_date = date('now')
    WHERE id = NEW.id;
END;

CREATE TRIGGER trg_enrollment_clear_grade_date
AFTER UPDATE OF grade ON enrollment
WHEN NEW.grade IS NULL
BEGIN
    UPDATE enrollment
    SET grade_date = NULL
    WHERE id = NEW.id;
END;
