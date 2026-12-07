using Common;
using SystemTests.Legacy.Mod04.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod04.E2eTests;

public class GreetUserPositiveApiTest : BaseE2eTest
{
    protected override Task SetMyGreeterClientAsync()
    {
        SetUpMyGreeterApiClient();
        return Task.CompletedTask;
    }

    [Fact]
    public async Task ShouldGreetUser()
    {
        var getUserResult = await _jsonPlaceholderClient!.GetUserAsync("1");
        getUserResult.ShouldBeSuccess();
        var name = getUserResult.Value!.Name;

        var greetResult = await _myGreeterApiClient!.Greetings().GreetAsync("1");
        greetResult.ShouldBeSuccess();
        greetResult.Value!.Message.ShouldBe($"Hello, {name}!");
    }
}
