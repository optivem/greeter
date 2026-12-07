using SystemTests.Legacy.Mod10.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod10.AcceptanceTests;

public class GreetUserPositiveTest : BaseAcceptanceTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetTheDefaultUser(Channel channel)
    {
        await Scenario(channel)
            .When().Greet()
            .Then().ShouldSucceed()
            .And().Greeting()
            .HasMessage("Hello, Leanne Graham!");
    }

    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetUserByTheNameJsonPlaceholderHas(Channel channel)
    {
        await Scenario(channel)
            .Given().User().WithId("2").WithName("Ervin Howell")
            .When().Greet().WithUserId("2")
            .Then().ShouldSucceed()
            .And().Greeting()
            .HasMessage("Hello, Ervin Howell!");
    }
}
