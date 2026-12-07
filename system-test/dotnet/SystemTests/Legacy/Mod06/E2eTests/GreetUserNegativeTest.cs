using Common;
using Dsl.Core.UseCase;
using Driver.Port.Dtos;
using SystemTests.Legacy.Mod06.E2eTests.Base;
using Optivem.Testing;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod06.E2eTests;

public class GreetUserNegativeTest : BaseE2eTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectUserIdThatIsNotANumber(Channel channel)
    {
        await SetChannelAsync(channel);

        var result = await _myGreeterDriver!.GreetAsync(new GreetRequest { UserId = "abc" });

        result.ShouldBeFailure();
        var error = result.Error;
        error.Message.ShouldBe("The request contains one or more validation errors");
        error.Fields!.ShouldContain(f => f.Field == "userId" && f.Message == "User id must be a positive integer");
    }
}
