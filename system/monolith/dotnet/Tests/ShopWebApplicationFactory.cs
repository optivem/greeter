using Microsoft.EntityFrameworkCore.Infrastructure;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Diagnostics;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using MyCompany.MyGreeter.Monolith.Data;

namespace MyCompany.MyGreeter.Monolith.Tests;

/// <summary>Hosts the monolith with an in-memory database, so tests need no running Postgres.</summary>
public sealed class ShopWebApplicationFactory : WebApplicationFactory<Program>
{
    private readonly string _databaseName = "TestDb-" + Guid.NewGuid();

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.ConfigureServices(services => UseInMemoryDatabase(services, _databaseName));
    }

    /// <summary>Points the app's database at the in-memory database called <paramref name="name"/>.</summary>
    public static void UseInMemoryDatabase(IServiceCollection services, string name)
    {
        var descriptor = services.SingleOrDefault(
            d => d.ServiceType == typeof(DbContextOptions<AppDbContext>));
        if (descriptor != null)
            services.Remove(descriptor);
        services.RemoveAll<IDbContextOptionsConfiguration<AppDbContext>>();
        // Placing an order opens a transaction, which the in-memory database doesn't support and only warns about.
        services.AddDbContext<AppDbContext>(options => options.UseInMemoryDatabase(name)
            .ConfigureWarnings(w => w.Ignore(InMemoryEventId.TransactionIgnoredWarning)));
    }
}
