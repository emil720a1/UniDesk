-- 1. Пошук студента за частиною ПІБ
SELECT id, full_name, record_number, email
FROM student
WHERE full_name LIKE '%Олег%'
ORDER BY full_name;

-- 2. Кількість студентів у кожній групі
SELECT g.name AS group_name, COUNT(s.id) AS students_count
FROM "group" g
LEFT JOIN student s ON s.group_id = g.id
GROUP BY g.id, g.name
ORDER BY g.name;

-- 3. Середня оцінка і кількість оцінок з дисципліни
SELECT c.name AS course_name,
       ROUND(AVG(e.grade), 2) AS average_grade,
       COUNT(e.grade) AS assessed_count
FROM course c
LEFT JOIN enrollment e ON e.course_id = c.id
GROUP BY c.id, c.name
ORDER BY c.name;

-- 4. Навантаження викладача
SELECT t.full_name AS teacher_name, COUNT(c.id) AS courses_count
FROM teacher t
LEFT JOIN course c ON c.teacher_id = t.id
GROUP BY t.id, t.full_name
ORDER BY t.full_name;

-- 5. Список академічних заборгованостей
SELECT s.full_name, g.name AS group_name, c.name AS course_name, e.grade
FROM enrollment e
JOIN student s ON s.id = e.student_id
JOIN "group" g ON g.id = s.group_id
JOIN course c ON c.id = e.course_id
WHERE e.grade IS NOT NULL AND e.grade < 60
ORDER BY s.full_name, c.name;

-- 6. Топ-5 студентів за середнім балом
SELECT s.full_name,
       ROUND(AVG(e.grade), 2) AS average_grade
FROM student s
JOIN enrollment e ON e.student_id = s.id
WHERE e.grade IS NOT NULL
GROUP BY s.id, s.full_name
ORDER BY average_grade DESC, s.full_name
LIMIT 5;

-- 7. Середній бал за факультетами
SELECT f.name AS faculty_name,
       ROUND(AVG(e.grade), 2) AS average_grade
FROM faculty f
JOIN "group" g ON g.faculty_id = f.id
JOIN student s ON s.group_id = g.id
JOIN enrollment e ON e.student_id = s.id
WHERE e.grade IS NOT NULL
GROUP BY f.id, f.name
ORDER BY average_grade DESC;

-- 8. Студенти без заборгованостей
SELECT s.full_name
FROM student s
JOIN enrollment e ON e.student_id = s.id
WHERE e.grade IS NOT NULL
GROUP BY s.id, s.full_name
HAVING SUM(CASE WHEN e.grade < 60 THEN 1 ELSE 0 END) = 0;

-- 9. Дисципліни конкретного викладача
SELECT c.name, c.credits, c.control_type
FROM course c
JOIN teacher t ON t.id = c.teacher_id
WHERE t.full_name = 'Іваненко Олена';

-- 10. Оцінки конкретного студента з назвою дисципліни
SELECT c.name AS course_name, e.grade, e.grade_date
FROM enrollment e
JOIN course c ON c.id = e.course_id
JOIN student s ON s.id = e.student_id
WHERE s.record_number = 'ST-1001'
ORDER BY c.name;
