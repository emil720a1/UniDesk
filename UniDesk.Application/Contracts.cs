using UniDesk.Domain;

namespace UniDesk.Application;

public interface IUnitOfWork
{
    Task<int> SaveChangesAsync(CancellationToken cancellationToken = default);
}

public interface IUniversityRepository
{
    IQueryable<Faculty> Faculties { get; }
    IQueryable<AcademicGroup> Groups { get; }
    IQueryable<Student> Students { get; }
    IQueryable<Teacher> Teachers { get; }
    IQueryable<Course> Courses { get; }
    IQueryable<Enrollment> Enrollments { get; }
    Task<T?> FindAsync<T>(int id, CancellationToken cancellationToken = default) where T : Entity;
    void Add<T>(T entity) where T : Entity;
    void Remove<T>(T entity) where T : Entity;
}
