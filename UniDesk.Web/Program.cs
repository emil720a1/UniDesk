using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllersWithViews();
builder.Services.AddDbContext<UniDesk.Infrastructure.UniversityDbContext>(options =>
    options.UseSqlite(builder.Configuration.GetConnectionString("Default") ?? "Data Source=unidesk.db"));
builder.Services.AddScoped<UniDesk.Application.IUniversityRepository, UniDesk.Infrastructure.UniversityRepository>();
builder.Services.AddScoped<UniDesk.Application.IUnitOfWork>(provider =>
    provider.GetRequiredService<UniDesk.Infrastructure.UniversityDbContext>());

var app = builder.Build();
using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider.GetRequiredService<UniDesk.Infrastructure.UniversityDbContext>();
    await db.Database.EnsureCreatedAsync();
    await UniDesk.Infrastructure.DatabaseSeeder.SeedAsync(db);
}

// Configure the HTTP request pipeline.
if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Home/Error");
    // The default HSTS value is 30 days. You may want to change this for production scenarios, see https://aka.ms/aspnetcore-hsts.
    app.UseHsts();
}

app.UseHttpsRedirection();
app.UseRouting();

app.UseAuthorization();

app.MapStaticAssets();

app.MapControllerRoute(
    name: "default",
    pattern: "{controller=Home}/{action=Index}/{id?}")
    .WithStaticAssets();


app.Run();
