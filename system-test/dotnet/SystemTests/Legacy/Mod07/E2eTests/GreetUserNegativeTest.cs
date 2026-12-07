using Dsl.Core.UseCase;
using SystemTests.Legacy.Mod07.E2eTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod07.E2eTests;

public class GreetUserNegativeTest : BaseE2eTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectUserIdThatIsNotANumber(Channel channel)
    {
        var myGreeter = await _app.MyGreeter(channel);
        (await myGreeter.Greet()
            .UserId("abc")
            .Execute())
            .ShouldFail()
            .ErrorMessage("The request contains one or more validation errors")
            .FieldErrorMessage("userId", "User id must be a positive integer");
    }
}
