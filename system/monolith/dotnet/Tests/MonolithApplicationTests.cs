using System.Net;
using System.Text.Json;
using Xunit;

namespace MyCompany.MyGreeter.Monolith.Tests;

public class MonolithApplicationTests : IClassFixture<MyGreeterWebApplicationFactory>
{
    private readonly MyGreeterWebApplicationFactory _factory;

    public MonolithApplicationTests(MyGreeterWebApplicationFactory factory)
    {
        _factory = factory;
    }

    [Fact]
    public async Task HealthEndpoint_ReturnsUp()
    {
        var client = _factory.CreateClient();
        var response = await client.GetAsync("/health");
        response.EnsureSuccessStatusCode();
    }

    [Fact]
    public async Task LivenessAndReadinessProbesArePublicAndShowNoDetails()
    {
        var client = _factory.CreateClient();

        foreach (var path in new[] { "/livez", "/readyz" })
        {
            var response = await client.GetAsync(path);

            Assert.Equal(HttpStatusCode.OK, response.StatusCode);
            using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
            Assert.Equal("UP", body.RootElement.GetProperty("status").GetString());
            Assert.False(body.RootElement.TryGetProperty("components", out _));
        }
    }

    [Fact]
    public async Task GreetsTheUserByName()
    {
        _factory.JsonPlaceholder.WithUser("1", "Leanne Graham");
        var client = _factory.CreateClient();

        var response = await client.GetAsync("/api/greetings/1");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal("Hello, Leanne Graham!", body.RootElement.GetProperty("message").GetString());
    }

    [Fact]
    public async Task AnswersNotFoundForAnUnknownUser()
    {
        var client = _factory.CreateClient();

        var response = await client.GetAsync("/api/greetings/9999");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal("User with id 9999 does not exist", body.RootElement.GetProperty("detail").GetString());
    }

    [Fact]
    public async Task RejectsAUserIdThatIsNotANumber()
    {
        var client = _factory.CreateClient();

        var response = await client.GetAsync("/api/greetings/abc");

        Assert.Equal(HttpStatusCode.UnprocessableEntity, response.StatusCode);
        using var body = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal("The request contains one or more validation errors", body.RootElement.GetProperty("detail").GetString());
        var error = body.RootElement.GetProperty("errors")[0];
        Assert.Equal("userId", error.GetProperty("field").GetString());
        Assert.Equal("User id must be a positive integer", error.GetProperty("message").GetString());
    }

    [Fact]
    public async Task ServesTheGreetingPage()
    {
        var client = _factory.CreateClient();

        var response = await client.GetAsync("/");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Contains("aria-label=\"User Id\"", await response.Content.ReadAsStringAsync());
    }
}
