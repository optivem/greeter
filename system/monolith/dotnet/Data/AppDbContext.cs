using Microsoft.EntityFrameworkCore;
using MyCompany.MyGreeter.Monolith.Core.Entities;

namespace MyCompany.MyGreeter.Monolith.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options)
    {
    }

    public DbSet<Greeting> Greetings { get; set; } = null!;
}
