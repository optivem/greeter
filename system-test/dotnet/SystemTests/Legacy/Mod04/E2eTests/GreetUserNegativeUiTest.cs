using Common;
using SystemTests.Legacy.Mod04.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod04.E2eTests;

public class GreetUserNegativeUiTest : BaseE2eTest
{
    protected override Task SetMyGreeterClientAsync()
    {
        return SetUpMyGreeterUiClientAsync();
    }

    [Fact]
    public async Task ShouldRejectUserIdThatIsNotANumber()
    {
        var greetingPage = await _myGreeterUiClient!.OpenGreetingPageAsync();

        await greetingPage.InputUserIdAsync("abc");
        await greetingPage.ClickGreetAsync();

        var result = await greetingPage.GetResultAsync();

        result.ShouldBeFailure();
        var error = result.Error;
        error.Message.ShouldBe("The request contains one or more validation errors");
        error.Fields!.ShouldContain(f => f.Field == "userId" && f.Message == "User id must be a positive integer");
    }
}
