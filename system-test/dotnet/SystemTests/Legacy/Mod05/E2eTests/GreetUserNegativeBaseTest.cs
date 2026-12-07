using Common;
using Driver.Port.Dtos;
using SystemTests.Legacy.Mod05.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod05.E2eTests;

public abstract class GreetUserNegativeBaseTest : BaseE2eTest
{
    [Fact]
    public async Task ShouldRejectUserIdThatIsNotANumber()
    {
        var result = await _myGreeterDriver!.GreetAsync(new GreetRequest { UserId = "abc" });

        result.ShouldBeFailure();
        var error = result.Error;
        error.Message.ShouldBe("The request contains one or more validation errors");
        error.Fields.ShouldNotBeNull();
        error.Fields!.ShouldContain(f => f.Field == "userId" && f.Message == "User id must be a positive integer");
    }
}
