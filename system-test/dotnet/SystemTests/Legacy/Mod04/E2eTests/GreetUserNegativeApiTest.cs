using Common;
using SystemTests.Legacy.Mod04.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod04.E2eTests;

public class GreetUserNegativeApiTest : BaseE2eTest
{
    protected override Task SetMyGreeterClientAsync()
    {
        SetUpMyGreeterApiClient();
        return Task.CompletedTask;
    }

    [Fact]
    public async Task ShouldRejectUserIdThatIsNotANumber()
    {
        var result = await _myGreeterApiClient!.Greetings().GreetAsync("abc");

        result.ShouldBeFailure();
        result.Error.Detail.ShouldBe("The request contains one or more validation errors");
        result.Error.Errors.ShouldNotBeNull();
        result.Error.Errors.ShouldContain(e => e.Field == "userId" && e.Message == "User id must be a positive integer");
    }
}
