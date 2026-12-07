using Common;
using SystemTests.Legacy.Mod04.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod04.E2eTests;

public class GreetUserPositiveUiTest : BaseE2eTest
{
    protected override Task SetMyGreeterClientAsync()
    {
        return SetUpMyGreeterUiClientAsync();
    }

    [Fact]
    public async Task ShouldGreetUser()
    {
        var getUserResult = await _jsonPlaceholderClient!.GetUserAsync("1");
        getUserResult.ShouldBeSuccess();
        var name = getUserResult.Value!.Name;

        var greetingPage = await _myGreeterUiClient!.OpenGreetingPageAsync();
        await greetingPage.InputUserIdAsync("1");
        await greetingPage.ClickGreetAsync();

        var result = await greetingPage.GetResultAsync();

        result.ShouldBeSuccess();
        result.Value.ShouldBe($"Hello, {name}!");
    }
}
