using Microsoft.EntityFrameworkCore;
using MyCompany.MyGreeter.Backend.Core.Entities;

namespace MyCompany.MyGreeter.Backend.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options)
    {
    }

    public DbSet<Greeting> Greetings { get; set; } = null!;
}
