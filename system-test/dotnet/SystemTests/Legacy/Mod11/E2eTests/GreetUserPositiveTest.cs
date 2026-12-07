using SystemTests.Legacy.Mod11.E2eTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod11.E2eTests;

public class GreetUserPositiveTest : BaseE2eTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetUser(Channel channel)
    {
        await Scenario(channel)
            .When().Greet()
            .Then().ShouldSucceed()
            .And().Greeting()
            .HasMessage("Hello, Leanne Graham!");
    }
}
