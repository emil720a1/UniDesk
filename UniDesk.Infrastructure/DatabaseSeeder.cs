using UniDesk.Domain;

namespace UniDesk.Infrastructure;

public static class DatabaseSeeder
{
    public static async Task SeedAsync(UniversityDbContext db)
    {
        if (db.Faculties.Any()) return;
        await db.Database.EnsureCreatedAsync();
        var faculties = new[]
        {
            new Faculty("Інформаційні технології", "ІТ"),
            new Faculty("Телекомунікації", "ТК"),
            new Faculty("Економіка та менеджмент", "ЕМ")
        };
        db.Faculties.AddRange(faculties);
        await db.SaveChangesAsync();

        var groups = new[]
        {
            new AcademicGroup("ТЦР-31", faculties[0].Id, 2024),
            new AcademicGroup("ІПЗ-32", faculties[0].Id, 2024),
            new AcademicGroup("КН-21", faculties[0].Id, 2025),
            new AcademicGroup("ТК-21", faculties[1].Id, 2025),
            new AcademicGroup("ТК-31", faculties[1].Id, 2024),
            new AcademicGroup("ЕМ-21", faculties[2].Id, 2025)
        };
        db.Groups.AddRange(groups);

        var teachers = new[]
        {
            new Teacher("Іваненко Олена", "ivanenko@example.org", faculties[0].Id),
            new Teacher("Петренко Сергій", "petrenko@example.org", faculties[1].Id),
            new Teacher("Мельник Наталія", "melnyk.t@example.org", faculties[0].Id),
            new Teacher("Кравченко Андрій", "kravchenko.t@example.org", faculties[0].Id),
            new Teacher("Бойко Марина", "boiko.t@example.org", faculties[0].Id),
            new Teacher("Шевчук Дмитро", "shevchuk.t@example.org", faculties[1].Id),
            new Teacher("Поліщук Оксана", "polishchuk.t@example.org", faculties[1].Id),
            new Teacher("Ткаченко Ірина", "tkachenko.t@example.org", faculties[2].Id),
            new Teacher("Романюк Павло", "romaniuk.t@example.org", faculties[2].Id),
            new Teacher("Савченко Вікторія", "savchenko.t@example.org", faculties[2].Id)
        };
        db.Teachers.AddRange(teachers);
        await db.SaveChangesAsync();

        var courses = new[]
        {
            new Course("Бази даних", 5, "Екзамен", teachers[0].Id),
            new Course("Програмування", 6, "Екзамен", teachers[0].Id),
            new Course("Комп’ютерні мережі", 4, "Екзамен", teachers[2].Id),
            new Course("Алгоритми та структури даних", 5, "Екзамен", teachers[3].Id),
            new Course("Веброзробка", 4, "Залік", teachers[4].Id),
            new Course("Інженерія програмного забезпечення", 5, "Екзамен", teachers[2].Id),
            new Course("Системне адміністрування", 4, "Залік", teachers[2].Id),
            new Course("Телекомунікаційні системи", 5, "Екзамен", teachers[1].Id),
            new Course("Інтернет речей", 4, "Залік", teachers[5].Id),
            new Course("Економіка підприємства", 5, "Екзамен", teachers[7].Id),
            new Course("Основи менеджменту", 4, "Залік", teachers[8].Id),
            new Course("Фінансова аналітика", 5, "Екзамен", teachers[9].Id)
        };
        db.Courses.AddRange(courses);

        var names = new[]
        {
            "Бондаренко Олег","Шевченко Марія","Коваленко Андрій","Мельник Софія","Бойко Артем",
            "Ткаченко Анна","Кравченко Максим","Олійник Дарина","Поліщук Назар","Савченко Катерина",
            "Лисенко Богдан","Мороз Анастасія","Павленко Ілля","Романюк Соломія","Гриценко Владислав",
            "Дорошенко Олена","Левченко Данило","Марченко Юлія","Сидоренко Кирило","Захаренко Христина",
            "Тимошенко Михайло","Клименко Вероніка","Петренко Олександр","Паламарчук Аліна","Гончар Дмитро",
            "Терещенко Вікторія","Коваль Роман","Семенюк Ольга"
        };
        var students = names.Select((name, i) =>
            new Student(name, $"ST-{1001 + i:0000}", i == 0 ? "oleg@example.org" : $"student{i + 1:00}@example.org",
                groups[i % groups.Length].Id)).ToList();
        db.Students.AddRange(students);
        await db.SaveChangesAsync();

        var random = new Random(4);
        foreach (var student in students)
        {
            foreach (var course in courses)
            {
                if (random.Next(0, 4) == 0) continue;
                var score = random.Next(48, 101);
                db.Enrollments.Add(new Enrollment(student.Id, course.Id, score));
            }
        }
        await db.SaveChangesAsync();
    }
}
