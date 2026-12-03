using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using UniDesk.Infrastructure;
using UniDesk.Domain;

namespace UniDesk.Web.Controllers;

[ApiController]
[Route("api/[controller]")]
public sealed class FacultiesController(UniversityDbContext db) : ControllerBase
{
    [HttpGet]
    public Task<List<Faculty>> Get() => db.Faculties.AsNoTracking().Include(x => x.Groups).Include(x => x.Teachers).ToListAsync();
    [HttpPost]
    public async Task<IActionResult> Post(FacultyRequest request)
    {
        var entity = new Faculty(request.Name, request.Code);
        db.Faculties.Add(entity); await db.SaveChangesAsync();
        return Ok(entity);
    }
    [HttpPut("{id:int}")]
    public async Task<IActionResult> Put(int id, FacultyRequest request)
    {
        var entity = await db.Faculties.FindAsync(id); if (entity is null) return NotFound();
        entity.SetName(request.Name); entity.SetCode(request.Code);
        await db.SaveChangesAsync(); return NoContent();
    }
    [HttpDelete("{id:int}")]
    public async Task<IActionResult> Delete(int id)
    {
        var entity = await db.Faculties.FindAsync(id); if (entity is null) return NotFound();
        if (await db.Groups.AnyAsync(x => x.FacultyId == id) || await db.Teachers.AnyAsync(x => x.FacultyId == id))
            return Conflict("Спочатку видаліть пов'язані групи та викладачів.");
        db.Faculties.Remove(entity); await db.SaveChangesAsync(); return NoContent();
    }
}

public sealed record FacultyRequest(string Name, string Code);

[ApiController]
[Route("api/[controller]")]
public sealed class StudentsController(UniversityDbContext db) : ControllerBase
{
    [HttpGet]
    public async Task<IActionResult> Get([FromQuery] string? search)
    {
        var query = db.Students.AsNoTracking().Include(x => x.Group).ThenInclude(x => x.Faculty).AsQueryable();
        if (!string.IsNullOrWhiteSpace(search)) query = query.Where(x => x.FullName.Contains(search));
        return Ok(await query.OrderBy(x => x.FullName).ToListAsync());
    }
    [HttpGet("{id:int}")]
    public async Task<IActionResult> GetById(int id)
    {
        var student = await db.Students.AsNoTracking().Include(x => x.Group).ThenInclude(x => x.Faculty)
            .Include(x => x.Enrollments).ThenInclude(x => x.Course).FirstOrDefaultAsync(x => x.Id == id);
        return student is null ? NotFound() : Ok(student);
    }
    [HttpPost]
    public async Task<IActionResult> Post(StudentRequest request)
    {
        if (!await db.Groups.AnyAsync(x => x.Id == request.GroupId)) return BadRequest("Невідома група.");
        var entity = new Student(request.FullName, request.RecordNumber, request.Email, request.GroupId);
        db.Students.Add(entity); await db.SaveChangesAsync(); return Ok(entity);
    }
}

public sealed record StudentRequest(string FullName, string RecordNumber, string Email, int GroupId);

[ApiController]
[Route("api/[controller]")]
public sealed class ReportsController(UniversityDbContext db) : ControllerBase
{
    [HttpGet("group-counts")]
    public Task<List<object>> GroupCounts() => db.Groups.AsNoTracking()
        .GroupJoin(db.Students, g => g.Id, s => s.GroupId, (g, students) => new { g.Name, Count = students.Count() })
        .Cast<object>().ToListAsync();

    [HttpGet("course-averages")]
    public async Task<IActionResult> CourseAverages()
    {
        var result = await db.Courses.AsNoTracking().Select(c => new
        {
            c.Name,
            Average = c.Enrollments.Where(e => e.Grade.HasValue).Average(e => e.Grade),
            Count = c.Enrollments.Count(e => e.Grade.HasValue)
        }).ToListAsync();
        return Ok(result);
    }

    [HttpGet("debts")]
    public async Task<IActionResult> Debts()
    {
        var result = await db.Enrollments.AsNoTracking()
            .Where(e => e.Grade.HasValue && e.Grade < 60)
            .Select(e => new { e.Student.FullName, Course = e.Course.Name, e.Grade })
            .ToListAsync();
        return Ok(result);
    }
}
