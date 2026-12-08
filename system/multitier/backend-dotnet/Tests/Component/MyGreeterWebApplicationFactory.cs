using Microsoft.EntityFrameworkCore.Infrastructure;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using MyCompany.MyGreeter.Backend.Core.Services.External;
using MyCompany.MyGreeter.Backend.Data;

namespace MyCompany.MyGreeter.Backend.Tests.Component;

/// <summary>Hosts the monolith with an in-memory database and a fake JSONPlaceholder, so tests need no running Postgres.</summary>
public sealed class MyGreeterWebApplicationFactory : WebApplicationFactory<Program>
{
    private readonly string _databaseName = "TestDb-" + Guid.NewGuid();

    /// <summary>The users the fake JSONPlaceholder knows; any other id is reported as missing.</summary>
    public FakeJsonPlaceholderClient JsonPlaceholder { get; } = new();

    protected override void ConfigureWebHost(IWebHostBuilder builder)
    {
        builder.ConfigureServices(services =>
        {
            UseInMemoryDatabase(services, _databaseName);
            services.RemoveAll<IJsonPlaceholderClient>();
            services.AddSingleton<IJsonPlaceholderClient>(JsonPlaceholder);
        });
    }

    /// <summary>Points the app's database at the in-memory database called <paramref name="name"/>.</summary>
    public static void UseInMemoryDatabase(IServiceCollection services, string name)
    {
        var descriptor = services.SingleOrDefault(
            d => d.ServiceType == typeof(DbContextOptions<AppDbContext>));
        if (descriptor != null)
            services.Remove(descriptor);
        services.RemoveAll<IDbContextOptionsConfiguration<AppDbContext>>();
        services.AddDbContext<AppDbContext>(options => options.UseInMemoryDatabase(name));
    }
}

public sealed class FakeJsonPlaceholderClient : IJsonPlaceholderClient
{
    private readonly Dictionary<string, string> _users = new();

    public FakeJsonPlaceholderClient WithUser(string userId, string name)
    {
        _users[userId] = name;
        return this;
    }

    public Task<string?> GetUserNameAsync(string userId) =>
        Task.FromResult(_users.TryGetValue(userId, out var name) ? name : null);
}
