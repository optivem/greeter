using SystemTests.Latest.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Latest.AcceptanceTests;

public class GreetUserPositiveTest : BaseAcceptanceTest
{
    [Trait("tag", "UC-001.1")]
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

    // Each test that stages a name of its own uses a user id of its own: the stub is shared by the parallel tests.
    [Trait("tag", "UC-001.2")]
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

    [Trait("tag", "UC-001.2")]
    [Theory]
    [ChannelData(ChannelType.API, AlsoForFirstRow = new[] { ChannelType.UI })]
    [ChannelInlineData("3", "Clementine Bauch")]
    [ChannelInlineData("4", "Patricia Lebsack")]
    [ChannelInlineData("5", "Chelsey Dietrich")]
    public async Task ShouldGreetUserWithAnyName(Channel channel, string userId, string name)
    {
        await Scenario(channel)
            .Given().User().WithId(userId).WithName(name)
            .When().Greet().WithUserId(userId)
            .Then().ShouldSucceed()
            .And().Greeting()
            .HasMessage($"Hello, {name}!");
    }
}
