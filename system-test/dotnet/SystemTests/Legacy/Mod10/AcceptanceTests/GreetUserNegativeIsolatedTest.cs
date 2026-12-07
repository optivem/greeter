using SystemTests.Legacy.Mod10.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Legacy.Mod10.AcceptanceTests;

[Collection("Isolated")]
[Trait("Category", "isolated")]
public class GreetUserNegativeIsolatedTest : BaseAcceptanceTest
{
    [Theory]
    [Isolated("takes the shared JSONPlaceholder stub down; parallel runs would find it failing")]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectGreetingWhenJsonPlaceholderIsUnavailable(Channel channel)
    {
        await Scenario(channel)
            .Given().JsonPlaceholder().Unavailable()
            .When().Greet()
            .Then().ShouldFail()
            .ErrorMessage("User information can't be retrieved right now");
    }
}
