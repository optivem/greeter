using Microsoft.EntityFrameworkCore;
using MyCompany.MyGreeter.Backend.Core.Exceptions;
using MyCompany.MyGreeter.Backend.Core.Services;
using MyCompany.MyGreeter.Backend.Data;
using MyCompany.MyGreeter.Backend.Tests.Component;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Unit;

public class GreetingServiceTests
{
    private readonly FakeJsonPlaceholderClient _jsonPlaceholder = new();
    private readonly AppDbContext _dbContext = new(new DbContextOptionsBuilder<AppDbContext>()
        .UseInMemoryDatabase("GreetingServiceTests-" + Guid.NewGuid())
        .Options);
    private readonly GreetingService _service;

    public GreetingServiceTests()
    {
        _service = new GreetingService(_jsonPlaceholder, _dbContext);
    }

    [Fact]
    public async Task GreetsTheUserByNameAndRecordsTheGreeting()
    {
        _jsonPlaceholder.WithUser("1", "Leanne Graham");

        var response = await _service.GreetAsync("1");

        Assert.Equal("Hello, Leanne Graham!", response.Message);
        var saved = await _dbContext.Greetings.SingleAsync();
        Assert.Equal(1, saved.UserId);
        Assert.Equal("Leanne Graham", saved.UserName);
    }

    [Fact]
    public async Task RejectsAnUnknownUser()
    {
        var exception = await Assert.ThrowsAsync<UnknownUserException>(() => _service.GreetAsync("9999"));

        Assert.Equal("User with id 9999 does not exist", exception.Message);
        Assert.Empty(await _dbContext.Greetings.ToListAsync());
    }

    [Fact]
    public async Task RejectsAUserIdThatIsNotAPositiveInteger()
    {
        var exception = await Assert.ThrowsAsync<ValidationException>(() => _service.GreetAsync("abc"));

        Assert.Equal("User id must be a positive integer", exception.Message);
        Assert.Empty(await _dbContext.Greetings.ToListAsync());
    }
}
