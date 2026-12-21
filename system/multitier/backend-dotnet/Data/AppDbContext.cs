using Microsoft.EntityFrameworkCore;
// optivem-sample:begin
using MyCompany.MyGreeter.Backend.Core.Entities;
// optivem-sample:end

namespace MyCompany.MyGreeter.Backend.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options)
    {
    }

    // optivem-sample:begin
    public DbSet<Greeting> Greetings { get; set; } = null!;
    // optivem-sample:end
}
