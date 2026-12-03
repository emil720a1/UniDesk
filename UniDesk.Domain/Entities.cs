namespace UniDesk.Domain;

public abstract class Entity
{
    public int Id { get; protected set; }
}

public sealed class Faculty : Entity
{
    public string Name { get; private set; } = null!;
    public string Code { get; private set; } = null!;
    public ICollection<AcademicGroup> Groups { get; private set; } = new List<AcademicGroup>();
    public ICollection<Teacher> Teachers { get; private set; } = new List<Teacher>();
    private Faculty() { }
    public Faculty(string name, string code)
    {
        SetName(name);
        SetCode(code);
    }
    public void SetName(string name) => Name = Guard.NotEmpty(name, nameof(name), 120);
    public void SetCode(string code) => Code = Guard.NotEmpty(code, nameof(code), 20);
}

public sealed class AcademicGroup : Entity
{
    public string Name { get; private set; } = null!;
    public int FacultyId { get; private set; }
    public Faculty Faculty { get; private set; } = null!;
    public int AdmissionYear { get; private set; }
    public ICollection<Student> Students { get; private set; } = new List<Student>();
    private AcademicGroup() { }
    public AcademicGroup(string name, int facultyId, int admissionYear)
    {
        SetName(name); FacultyId = facultyId; SetAdmissionYear(admissionYear);
    }
    public void SetName(string name) => Name = Guard.NotEmpty(name, nameof(name), 40);
    public void SetAdmissionYear(int year)
    {
        if (year is < 1900 or > 2100) throw new ArgumentOutOfRangeException(nameof(year));
        AdmissionYear = year;
    }
}

public sealed class Student : Entity
{
    public string FullName { get; private set; } = null!;
    public string RecordNumber { get; private set; } = null!;
    public string Email { get; private set; } = null!;
    public int GroupId { get; private set; }
    public AcademicGroup Group { get; private set; } = null!;
    public ICollection<Enrollment> Enrollments { get; private set; } = new List<Enrollment>();
    private Student() { }
    public Student(string fullName, string recordNumber, string email, int groupId)
    {
        SetFullName(fullName); SetRecordNumber(recordNumber); SetEmail(email); GroupId = groupId;
    }
    public void SetFullName(string value) => FullName = Guard.NotEmpty(value, nameof(value), 120);
    public void SetRecordNumber(string value)
    {
        if (!System.Text.RegularExpressions.Regex.IsMatch(value, @"^ST-\d{4}$"))
            throw new ArgumentException("Номер має формат ST-XXXX.", nameof(value));
        RecordNumber = value;
    }
    public void SetEmail(string value)
    {
        if (!System.Text.RegularExpressions.Regex.IsMatch(value, @"^[^@\s]+@[^@\s]+\.[^@\s]+$"))
            throw new ArgumentException("Некоректна адреса електронної пошти.", nameof(value));
        Email = value;
    }
}

public sealed class Teacher : Entity
{
    public string FullName { get; private set; } = null!;
    public string Email { get; private set; } = null!;
    public int FacultyId { get; private set; }
    public Faculty Faculty { get; private set; } = null!;
    public ICollection<Course> Courses { get; private set; } = new List<Course>();
    private Teacher() { }
    public Teacher(string fullName, string email, int facultyId)
    {
        FullName = Guard.NotEmpty(fullName, nameof(fullName), 120);
        if (!email.Contains('@')) throw new ArgumentException("Некоректна e-mail адреса.", nameof(email));
        Email = email; FacultyId = facultyId;
    }
}

public sealed class Course : Entity
{
    public string Name { get; private set; } = null!;
    public int Credits { get; private set; }
    public string? ControlType { get; private set; }
    public int TeacherId { get; private set; }
    public Teacher Teacher { get; private set; } = null!;
    public ICollection<Enrollment> Enrollments { get; private set; } = new List<Enrollment>();
    private Course() { }
    public Course(string name, int credits, string? controlType, int teacherId)
    {
        Name = Guard.NotEmpty(name, nameof(name), 120);
        if (credits is < 1 or > 60) throw new ArgumentOutOfRangeException(nameof(credits));
        if (controlType is not (null or "Екзамен" or "Залік")) throw new ArgumentException("Некоректна форма контролю.");
        Credits = credits; ControlType = controlType; TeacherId = teacherId;
    }
}

public sealed class Enrollment : Entity
{
    public int StudentId { get; private set; }
    public Student Student { get; private set; } = null!;
    public int CourseId { get; private set; }
    public Course Course { get; private set; } = null!;
    public int? Grade { get; private set; }
    public DateOnly? GradeDate { get; private set; }
    private Enrollment() { }
    public Enrollment(int studentId, int courseId, int? grade)
    {
        StudentId = studentId; CourseId = courseId; SetGrade(grade);
    }
    public void SetGrade(int? grade)
    {
        if (grade is < 0 or > 100) throw new ArgumentOutOfRangeException(nameof(grade));
        if (Grade != grade)
        {
            Grade = grade;
            GradeDate = grade.HasValue ? DateOnly.FromDateTime(DateTime.UtcNow) : null;
        }
    }
}

public static class Guard
{
    public static string NotEmpty(string value, string name, int maxLength)
    {
        if (string.IsNullOrWhiteSpace(value)) throw new ArgumentException("Значення обов'язкове.", name);
        if (value.Length > maxLength) throw new ArgumentOutOfRangeException(name);
        return value.Trim();
    }
}
