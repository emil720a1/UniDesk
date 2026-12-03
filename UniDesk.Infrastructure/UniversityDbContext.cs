using Microsoft.EntityFrameworkCore;
using UniDesk.Application;
using UniDesk.Domain;

namespace UniDesk.Infrastructure;

public sealed class UniversityDbContext : DbContext, IUnitOfWork
{
    public UniversityDbContext(DbContextOptions<UniversityDbContext> options) : base(options) { }
    public DbSet<Faculty> Faculties => Set<Faculty>();
    public DbSet<AcademicGroup> Groups => Set<AcademicGroup>();
    public DbSet<Student> Students => Set<Student>();
    public DbSet<Teacher> Teachers => Set<Teacher>();
    public DbSet<Course> Courses => Set<Course>();
    public DbSet<Enrollment> Enrollments => Set<Enrollment>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Faculty>(b =>
        {
            b.ToTable("Faculty"); b.HasKey(x => x.Id); b.Property(x => x.Name).HasMaxLength(120).IsRequired();
            b.Property(x => x.Code).HasMaxLength(20).IsRequired(); b.HasIndex(x => x.Name).IsUnique(); b.HasIndex(x => x.Code).IsUnique();
        });
        modelBuilder.Entity<AcademicGroup>(b =>
        {
            b.ToTable("AcademicGroup"); b.HasKey(x => x.Id); b.Property(x => x.Name).HasMaxLength(40).IsRequired();
            b.HasIndex(x => x.Name).IsUnique(); b.HasIndex(x => x.FacultyId);
            b.HasOne(x => x.Faculty).WithMany(x => x.Groups).HasForeignKey(x => x.FacultyId).OnDelete(DeleteBehavior.Restrict);
            b.ToTable(t => t.HasCheckConstraint("CK_Group_Year", "AdmissionYear BETWEEN 1900 AND 2100"));
        });
        modelBuilder.Entity<Student>(b =>
        {
            b.ToTable("Student"); b.HasKey(x => x.Id); b.Property(x => x.FullName).HasMaxLength(120).IsRequired();
            b.Property(x => x.RecordNumber).HasMaxLength(30).IsRequired(); b.Property(x => x.Email).HasMaxLength(120).IsRequired();
            b.HasIndex(x => x.RecordNumber).IsUnique(); b.HasIndex(x => x.Email).IsUnique(); b.HasIndex(x => x.FullName); b.HasIndex(x => x.GroupId);
            b.HasOne(x => x.Group).WithMany(x => x.Students).HasForeignKey(x => x.GroupId).OnDelete(DeleteBehavior.Restrict);
        });
        modelBuilder.Entity<Teacher>(b =>
        {
            b.ToTable("Teacher"); b.HasKey(x => x.Id); b.Property(x => x.FullName).HasMaxLength(120).IsRequired();
            b.Property(x => x.Email).HasMaxLength(120).IsRequired(); b.HasIndex(x => x.Email).IsUnique(); b.HasIndex(x => x.FacultyId);
            b.HasOne(x => x.Faculty).WithMany(x => x.Teachers).HasForeignKey(x => x.FacultyId).OnDelete(DeleteBehavior.Restrict);
        });
        modelBuilder.Entity<Course>(b =>
        {
            b.ToTable("Course"); b.HasKey(x => x.Id); b.Property(x => x.Name).HasMaxLength(120).IsRequired();
            b.HasIndex(x => x.Name).IsUnique(); b.HasIndex(x => x.TeacherId);
            b.HasOne(x => x.Teacher).WithMany(x => x.Courses).HasForeignKey(x => x.TeacherId).OnDelete(DeleteBehavior.Restrict);
            b.ToTable(t => t.HasCheckConstraint("CK_Course_Credits", "Credits BETWEEN 1 AND 60"));
        });
        modelBuilder.Entity<Enrollment>(b =>
        {
            b.ToTable("Enrollment"); b.HasKey(x => x.Id); b.HasIndex(x => new { x.StudentId, x.CourseId }).IsUnique();
            b.HasIndex(x => x.CourseId); b.HasIndex(x => x.Grade);
            b.Property(x => x.GradeDate).HasConversion(v => v.HasValue ? v.Value.ToString("yyyy-MM-dd") : null,
                v => v == null ? null : DateOnly.Parse(v));
            b.HasOne(x => x.Student).WithMany(x => x.Enrollments).HasForeignKey(x => x.StudentId).OnDelete(DeleteBehavior.Restrict);
            b.HasOne(x => x.Course).WithMany(x => x.Enrollments).HasForeignKey(x => x.CourseId).OnDelete(DeleteBehavior.Restrict);
            b.ToTable(t => t.HasCheckConstraint("CK_Enrollment_Grade", "Grade IS NULL OR Grade BETWEEN 0 AND 100"));
        });
    }
}

public sealed class UniversityRepository(UniversityDbContext db) : IUniversityRepository
{
    public IQueryable<Faculty> Faculties => db.Faculties;
    public IQueryable<AcademicGroup> Groups => db.Groups;
    public IQueryable<Student> Students => db.Students;
    public IQueryable<Teacher> Teachers => db.Teachers;
    public IQueryable<Course> Courses => db.Courses;
    public IQueryable<Enrollment> Enrollments => db.Enrollments;
    public Task<T?> FindAsync<T>(int id, CancellationToken cancellationToken = default) where T : Entity =>
        db.Set<T>().FindAsync([id], cancellationToken).AsTask();
    public void Add<T>(T entity) where T : Entity => db.Set<T>().Add(entity);
    public void Remove<T>(T entity) where T : Entity => db.Set<T>().Remove(entity);
}
