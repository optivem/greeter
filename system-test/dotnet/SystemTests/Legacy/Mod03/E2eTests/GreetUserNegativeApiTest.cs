using System.Text.Json;
using SystemTests.Legacy.Mod03.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod03.E2eTests;

public class GreetUserNegativeApiTest : BaseE2eTest
{
    protected override Task SetMyGreeterRawAsync()
    {
        SetUpMyGreeterHttpClient();
        return Task.CompletedTask;
    }

    [Fact]
    public async Task ShouldRejectUserIdThatIsNotANumber()
    {
        var uri = new Uri(_configuration.MyGreeterApiBaseUrl + "/api/greetings/abc");
        var request = new HttpRequestMessage(HttpMethod.Get, uri);
        var response = await _myGreeterApiHttpClient!.SendAsync(request);

        ((int)response.StatusCode).ShouldBe(422);
        var body = await response.Content.ReadAsStringAsync();
        using var doc = JsonDocument.Parse(body);
        var root = doc.RootElement;
        root.GetProperty("detail").GetString().ShouldBe("The request contains one or more validation errors");
        var errors = root.GetProperty("errors");
        errors.GetArrayLength().ShouldBeGreaterThan(0);
        var found = false;
        foreach (var err in errors.EnumerateArray())
        {
            if (err.GetProperty("field").GetString() == "userId" && err.GetProperty("message").GetString() == "User id must be a positive integer")
            {
                found = true;
                break;
            }
        }
        found.ShouldBeTrue();
    }
}
