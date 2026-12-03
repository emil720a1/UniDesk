using UniDesk.Domain;

namespace UniDesk.Tests;

public sealed class DomainTests
{
    [Fact]
    public void StudentRejectsInvalidRecordNumber()
    {
        Assert.Throws<ArgumentException>(() => new Student("Олег", "ABC", "oleg@example.org", 1));
    }

    [Theory]
    [InlineData(-1)]
    [InlineData(101)]
    public void EnrollmentRejectsInvalidGrade(int grade)
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => new Enrollment(1, 1, grade));
    }

    [Fact]
    public void EnrollmentAcceptsGradeBoundaryAndSetsDate()
    {
        var result = new Enrollment(1, 1, 100);
        Assert.Equal(100, result.Grade);
        Assert.NotNull(result.GradeDate);
    }

    [Fact]
    public void CourseRejectsInvalidCredits()
    {
        Assert.Throws<ArgumentOutOfRangeException>(() => new Course("БД", 0, "Екзамен", 1));
    }
}
