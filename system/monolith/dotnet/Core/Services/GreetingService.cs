using System.Text.RegularExpressions;
using MyCompany.MyGreeter.Monolith.Core.Dtos;
using MyCompany.MyGreeter.Monolith.Core.Entities;
using MyCompany.MyGreeter.Monolith.Core.Exceptions;
using MyCompany.MyGreeter.Monolith.Core.Services.External;
using MyCompany.MyGreeter.Monolith.Data;

namespace MyCompany.MyGreeter.Monolith.Core.Services;

public partial class GreetingService
{
    [GeneratedRegex("^[0-9]{1,9}$")]
    private static partial Regex UserIdPattern();

    private readonly IJsonPlaceholderClient _jsonPlaceholderClient;
    private readonly AppDbContext _dbContext;

    public GreetingService(IJsonPlaceholderClient jsonPlaceholderClient, AppDbContext dbContext)
    {
        _jsonPlaceholderClient = jsonPlaceholderClient;
        _dbContext = dbContext;
    }

    /// <summary>Greets the user by the name JSONPlaceholder has for the id, and records the greeting served.</summary>
    public async Task<GreetingResponse> GreetAsync(string? userId)
    {
        if (userId == null || !UserIdPattern().IsMatch(userId))
        {
            throw new ValidationException("userId", "User id must be a positive integer");
        }

        var name = await _jsonPlaceholderClient.GetUserNameAsync(userId)
            ?? throw new UnknownUserException(userId);

        _dbContext.Greetings.Add(new Greeting(long.Parse(userId), name, DateTime.UtcNow));
        await _dbContext.SaveChangesAsync();

        return new GreetingResponse($"Hello, {name}!");
    }
}
