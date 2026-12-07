using System.Text.Json;
using SystemTests.Legacy.Mod03.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod03.E2eTests;

public class GreetUserPositiveApiTest : BaseE2eTest
{
    protected override Task SetMyGreeterRawAsync()
    {
        SetUpMyGreeterHttpClient();
        return Task.CompletedTask;
    }

    [Fact]
    public async Task ShouldGreetUser()
    {
        var getUserRequest = new HttpRequestMessage(HttpMethod.Get, new Uri(_configuration.JsonPlaceholderBaseUrl + "/users/1"));
        var getUserResponse = await _jsonPlaceholderHttpClient!.SendAsync(getUserRequest);
        ((int)getUserResponse.StatusCode).ShouldBe(200);
        using var userDoc = JsonDocument.Parse(await getUserResponse.Content.ReadAsStringAsync());
        var name = userDoc.RootElement.GetProperty("name").GetString();

        var greetRequest = new HttpRequestMessage(HttpMethod.Get, new Uri(_configuration.MyGreeterApiBaseUrl + "/api/greetings/1"));
        var greetResponse = await _myGreeterApiHttpClient!.SendAsync(greetRequest);

        ((int)greetResponse.StatusCode).ShouldBe(200);
        using var greetingDoc = JsonDocument.Parse(await greetResponse.Content.ReadAsStringAsync());
        greetingDoc.RootElement.GetProperty("message").GetString().ShouldBe($"Hello, {name}!");
    }
}
