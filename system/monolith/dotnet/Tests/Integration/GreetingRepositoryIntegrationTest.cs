using Microsoft.EntityFrameworkCore;
using MyCompany.MyGreeter.Monolith.Core.Entities;
using Xunit;

namespace MyCompany.MyGreeter.Monolith.Tests.Integration;

[Trait("Category", "Integration")]
public class GreetingRepositoryIntegrationTest : AbstractIntegrationTest
{
    [Fact]
    public async Task SavesAndReadsBackGreeting()
    {
        var greetedAt = new DateTime(2026, 1, 1, 12, 0, 0, DateTimeKind.Utc);

        var greeting = new Greeting(1, "Leanne Graham", greetedAt);
        DbContext.Greetings.Add(greeting);
        await DbContext.SaveChangesAsync();

        DbContext.ChangeTracker.Clear();

        var found = await DbContext.Greetings.SingleAsync(g => g.Id == greeting.Id);
        Assert.Equal(1, found.UserId);
        Assert.Equal("Leanne Graham", found.UserName);
        Assert.Equal(greetedAt, found.GreetedAt);
    }
}
