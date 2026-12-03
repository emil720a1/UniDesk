PRAGMA foreign_keys=OFF;
BEGIN TRANSACTION;
CREATE TABLE faculty (
    id INTEGER PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE
);
INSERT INTO faculty VALUES(1,'Інформаційні технології','ІТ');
INSERT INTO faculty VALUES(2,'Телекомунікації','ТК');
INSERT INTO faculty VALUES(3,'Економіка та менеджмент','ЕМ');
CREATE TABLE IF NOT EXISTS "group" (
    id INTEGER PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE,
    faculty_id INTEGER NOT NULL,
    admission_year INTEGER NOT NULL CHECK (admission_year BETWEEN 1900 AND 2100),
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE RESTRICT
);
INSERT INTO "group" VALUES(1,'ТЦР-31',1,2024);
INSERT INTO "group" VALUES(2,'ІПЗ-32',1,2024);
INSERT INTO "group" VALUES(3,'КН-21',1,2025);
INSERT INTO "group" VALUES(4,'ТК-21',2,2025);
INSERT INTO "group" VALUES(5,'ТК-31',2,2024);
INSERT INTO "group" VALUES(6,'ЕМ-21',3,2025);
CREATE TABLE student (
    id INTEGER PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    record_number VARCHAR(30) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    group_id INTEGER NOT NULL,
    FOREIGN KEY (group_id) REFERENCES "group"(id) ON DELETE RESTRICT
);
INSERT INTO student VALUES(1,'Бондаренко Олег','ST-1001','oleg@example.org',1);
INSERT INTO student VALUES(2,'Шевченко Марія','ST-1002','maria@example.org',1);
INSERT INTO student VALUES(3,'Коваленко Андрій','ST-1003','andrii@example.org',4);
INSERT INTO student VALUES(4,'Мельник Софія','ST-1004','student04@example.org',2);
INSERT INTO student VALUES(5,'Бойко Артем','ST-1005','student05@example.org',2);
INSERT INTO student VALUES(6,'Ткаченко Анна','ST-1006','student06@example.org',3);
INSERT INTO student VALUES(7,'Кравченко Максим','ST-1007','student07@example.org',3);
INSERT INTO student VALUES(8,'Олійник Дарина','ST-1008','student08@example.org',4);
INSERT INTO student VALUES(9,'Поліщук Назар','ST-1009','student09@example.org',5);
INSERT INTO student VALUES(10,'Савченко Катерина','ST-1010','student10@example.org',5);
INSERT INTO student VALUES(11,'Лисенко Богдан','ST-1011','student11@example.org',6);
INSERT INTO student VALUES(12,'Мороз Анастасія','ST-1012','student12@example.org',6);
INSERT INTO student VALUES(13,'Павленко Ілля','ST-1013','student13@example.org',1);
INSERT INTO student VALUES(14,'Романюк Соломія','ST-1014','student14@example.org',2);
INSERT INTO student VALUES(15,'Гриценко Владислав','ST-1015','student15@example.org',3);
INSERT INTO student VALUES(16,'Дорошенко Олена','ST-1016','student16@example.org',4);
INSERT INTO student VALUES(17,'Левченко Данило','ST-1017','student17@example.org',5);
INSERT INTO student VALUES(18,'Марченко Юлія','ST-1018','student18@example.org',6);
INSERT INTO student VALUES(19,'Сидоренко Кирило','ST-1019','student19@example.org',1);
INSERT INTO student VALUES(20,'Захаренко Христина','ST-1020','student20@example.org',2);
INSERT INTO student VALUES(21,'Тимошенко Михайло','ST-1021','student21@example.org',3);
INSERT INTO student VALUES(22,'Клименко Вероніка','ST-1022','student22@example.org',4);
INSERT INTO student VALUES(23,'Петренко Олександр','ST-1023','student23@example.org',5);
INSERT INTO student VALUES(24,'Паламарчук Аліна','ST-1024','student24@example.org',6);
INSERT INTO student VALUES(25,'Гончар Дмитро','ST-1025','student25@example.org',1);
INSERT INTO student VALUES(26,'Терещенко Вікторія','ST-1026','student26@example.org',2);
INSERT INTO student VALUES(27,'Коваль Роман','ST-1027','student27@example.org',3);
INSERT INTO student VALUES(28,'Семенюк Ольга','ST-1028','student28@example.org',4);
CREATE TABLE teacher (
    id INTEGER PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    faculty_id INTEGER NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(id) ON DELETE RESTRICT
);
INSERT INTO teacher VALUES(1,'Іваненко Олена','ivanenko@example.org',1);
INSERT INTO teacher VALUES(2,'Петренко Сергій','petrenko@example.org',2);
INSERT INTO teacher VALUES(3,'Мельник Наталія','melnyk.t@example.org',1);
INSERT INTO teacher VALUES(4,'Кравченко Андрій','kravchenko.t@example.org',1);
INSERT INTO teacher VALUES(5,'Бойко Марина','boiko.t@example.org',1);
INSERT INTO teacher VALUES(6,'Шевчук Дмитро','shevchuk.t@example.org',2);
INSERT INTO teacher VALUES(7,'Поліщук Оксана','polishchuk.t@example.org',2);
INSERT INTO teacher VALUES(8,'Ткаченко Ірина','tkachenko.t@example.org',3);
INSERT INTO teacher VALUES(9,'Романюк Павло','romaniuk.t@example.org',3);
INSERT INTO teacher VALUES(10,'Савченко Вікторія','savchenko.t@example.org',3);
CREATE TABLE course (
    id INTEGER PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    credits INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 60),
    control_type VARCHAR(20) CHECK (control_type IS NULL OR control_type IN ('Екзамен', 'Залік')),
    teacher_id INTEGER NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teacher(id) ON DELETE RESTRICT
);
INSERT INTO course VALUES(1,'Бази даних',5,'Екзамен',1);
INSERT INTO course VALUES(2,'Програмування',6,'Екзамен',1);
INSERT INTO course VALUES(3,'Комп’ютерні мережі',4,'Екзамен',3);
INSERT INTO course VALUES(4,'Алгоритми та структури даних',5,'Екзамен',4);
INSERT INTO course VALUES(5,'Веброзробка',4,'Залік',5);
INSERT INTO course VALUES(6,'Інженерія програмного забезпечення',5,'Екзамен',3);
INSERT INTO course VALUES(7,'Системне адміністрування',4,'Залік',3);
INSERT INTO course VALUES(8,'Телекомунікаційні системи',5,'Екзамен',2);
INSERT INTO course VALUES(9,'Інтернет речей',4,'Залік',6);
INSERT INTO course VALUES(10,'Економіка підприємства',5,'Екзамен',8);
INSERT INTO course VALUES(11,'Основи менеджменту',4,'Залік',9);
INSERT INTO course VALUES(12,'Фінансова аналітика',5,'Екзамен',10);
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
INSERT INTO enrollment VALUES(1,1,1,92,'2026-11-01');
INSERT INTO enrollment VALUES(2,1,2,88,'2026-11-03');
INSERT INTO enrollment VALUES(3,1,3,76,'2026-11-05');
INSERT INTO enrollment VALUES(4,1,4,83,'2026-11-07');
INSERT INTO enrollment VALUES(5,2,1,79,'2026-11-01');
INSERT INTO enrollment VALUES(6,2,2,71,'2026-11-03');
INSERT INTO enrollment VALUES(7,2,5,92,'2026-11-09');
INSERT INTO enrollment VALUES(8,3,1,58,'2026-11-02');
INSERT INTO enrollment VALUES(9,3,8,65,'2026-11-08');
INSERT INTO enrollment VALUES(10,3,9,48,'2026-11-10');
INSERT INTO enrollment VALUES(11,4,1,95,'2026-11-01');
INSERT INTO enrollment VALUES(12,4,3,87,'2026-11-05');
INSERT INTO enrollment VALUES(13,4,6,81,'2026-11-11');
INSERT INTO enrollment VALUES(14,5,2,74,'2026-11-03');
INSERT INTO enrollment VALUES(15,5,4,69,'2026-11-07');
INSERT INTO enrollment VALUES(16,5,7,88,'2026-11-12');
INSERT INTO enrollment VALUES(17,6,1,84,'2026-11-01');
INSERT INTO enrollment VALUES(18,6,5,90,'2026-11-09');
INSERT INTO enrollment VALUES(19,6,6,77,'2026-11-11');
INSERT INTO enrollment VALUES(20,7,3,55,'2026-11-05');
INSERT INTO enrollment VALUES(21,7,4,62,'2026-11-07');
INSERT INTO enrollment VALUES(22,7,7,73,'2026-11-12');
INSERT INTO enrollment VALUES(23,8,8,68,'2026-11-08');
INSERT INTO enrollment VALUES(24,8,9,85,'2026-11-10');
INSERT INTO enrollment VALUES(25,8,10,91,'2026-11-13');
INSERT INTO enrollment VALUES(26,9,8,47,'2026-11-08');
INSERT INTO enrollment VALUES(27,9,9,53,'2026-11-10');
INSERT INTO enrollment VALUES(28,9,11,78,'2026-11-14');
INSERT INTO enrollment VALUES(29,10,10,86,'2026-11-13');
INSERT INTO enrollment VALUES(30,10,11,82,'2026-11-14');
INSERT INTO enrollment VALUES(31,10,12,94,'2026-11-15');
INSERT INTO enrollment VALUES(32,11,1,67,'2026-11-01');
INSERT INTO enrollment VALUES(33,11,2,72,'2026-11-03');
INSERT INTO enrollment VALUES(34,11,3,80,'2026-11-05');
INSERT INTO enrollment VALUES(35,12,10,89,'2026-11-13');
INSERT INTO enrollment VALUES(36,12,11,75,'2026-11-14');
INSERT INTO enrollment VALUES(37,12,12,70,'2026-11-15');
INSERT INTO enrollment VALUES(38,13,1,63,'2026-11-01');
INSERT INTO enrollment VALUES(39,13,4,59,'2026-11-07');
INSERT INTO enrollment VALUES(40,13,6,66,'2026-11-11');
INSERT INTO enrollment VALUES(41,14,2,96,'2026-11-03');
INSERT INTO enrollment VALUES(42,14,5,91,'2026-11-09');
INSERT INTO enrollment VALUES(43,14,7,88,'2026-11-12');
INSERT INTO enrollment VALUES(44,15,3,74,'2026-11-05');
INSERT INTO enrollment VALUES(45,15,4,81,'2026-11-07');
INSERT INTO enrollment VALUES(46,15,6,69,'2026-11-11');
INSERT INTO enrollment VALUES(47,16,8,57,'2026-11-08');
INSERT INTO enrollment VALUES(48,16,9,64,'2026-11-10');
INSERT INTO enrollment VALUES(49,16,10,79,'2026-11-13');
INSERT INTO enrollment VALUES(50,17,10,83,'2026-11-13');
INSERT INTO enrollment VALUES(51,17,11,90,'2026-11-14');
INSERT INTO enrollment VALUES(52,17,12,76,'2026-11-15');
INSERT INTO enrollment VALUES(53,18,1,72,'2026-11-01');
INSERT INTO enrollment VALUES(54,18,2,68,'2026-11-03');
INSERT INTO enrollment VALUES(55,18,5,87,'2026-11-09');
INSERT INTO enrollment VALUES(56,19,3,93,'2026-11-05');
INSERT INTO enrollment VALUES(57,19,4,85,'2026-11-07');
INSERT INTO enrollment VALUES(58,19,7,78,'2026-11-12');
INSERT INTO enrollment VALUES(59,20,8,61,'2026-11-08');
INSERT INTO enrollment VALUES(60,20,9,72,'2026-11-10');
INSERT INTO enrollment VALUES(61,20,10,84,'2026-11-13');
INSERT INTO enrollment VALUES(62,21,1,54,'2026-11-01');
INSERT INTO enrollment VALUES(63,21,2,66,'2026-11-03');
INSERT INTO enrollment VALUES(64,21,6,71,'2026-11-11');
INSERT INTO enrollment VALUES(65,22,10,92,'2026-11-13');
INSERT INTO enrollment VALUES(66,22,11,86,'2026-11-14');
INSERT INTO enrollment VALUES(67,22,12,80,'2026-11-15');
INSERT INTO enrollment VALUES(68,23,8,77,'2026-11-08');
INSERT INTO enrollment VALUES(69,23,9,73,'2026-11-10');
INSERT INTO enrollment VALUES(70,23,12,69,'2026-11-15');
INSERT INTO enrollment VALUES(71,24,10,65,'2026-11-13');
INSERT INTO enrollment VALUES(72,24,11,58,'2026-11-14');
INSERT INTO enrollment VALUES(73,24,12,74,'2026-11-15');
INSERT INTO enrollment VALUES(74,25,1,88,'2026-11-01');
INSERT INTO enrollment VALUES(75,25,3,82,'2026-11-05');
INSERT INTO enrollment VALUES(76,25,4,91,'2026-11-07');
INSERT INTO enrollment VALUES(77,26,2,79,'2026-11-03');
INSERT INTO enrollment VALUES(78,26,5,84,'2026-11-09');
INSERT INTO enrollment VALUES(79,26,7,74,'2026-11-12');
INSERT INTO enrollment VALUES(80,27,3,68,'2026-11-05');
INSERT INTO enrollment VALUES(81,27,6,76,'2026-11-11');
INSERT INTO enrollment VALUES(82,27,8,83,'2026-11-08');
INSERT INTO enrollment VALUES(83,28,10,87,'2026-11-13');
INSERT INTO enrollment VALUES(84,28,11,81,'2026-11-14');
INSERT INTO enrollment VALUES(85,28,12,93,'2026-11-15');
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
CREATE INDEX ix_group_faculty_id ON "group"(faculty_id);
CREATE INDEX ix_student_group_id ON student(group_id);
CREATE INDEX ix_student_full_name ON student(full_name);
CREATE INDEX ix_teacher_faculty_id ON teacher(faculty_id);
CREATE INDEX ix_course_teacher_id ON course(teacher_id);
CREATE INDEX ix_enrollment_course_id ON enrollment(course_id);
CREATE INDEX ix_enrollment_grade ON enrollment(grade);
COMMIT;
