using Dsl.Core.UseCase;
using SystemTests.Legacy.Mod07.E2eTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod07.E2eTests;

public class GreetUserPositiveTest : BaseE2eTest
{
    private const string UserId = "1";
    private const string Greeting = "Hello, Leanne Graham!";

    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetUser(Channel channel)
    {
        var myGreeter = await _app.MyGreeter(channel);
        (await myGreeter.Greet()
            .UserId(UserId)
            .Execute())
            .ShouldSucceed()
            .Message(Greeting);
    }
}
