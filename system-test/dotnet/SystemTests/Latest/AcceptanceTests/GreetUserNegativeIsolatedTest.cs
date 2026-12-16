using SystemTests.Latest.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Latest.AcceptanceTests;

[Collection("Isolated")]
[Trait("Category", "isolated")]
public class GreetUserNegativeIsolatedTest : BaseAcceptanceTest
{
    private const string JsonPlaceholderUnavailable = "User information can't be retrieved right now";

    [Trait("tag", "UC-001.5")]
    [Theory]
    [Isolated("takes the shared JSONPlaceholder stub down; parallel runs would find it failing")]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectGreetingWhenJsonPlaceholderIsUnavailable(Channel channel)
    {
        await Scenario(channel)
            .Given().JsonPlaceholder().Unavailable()
            .When().Greet()
            .Then().ShouldFail()
            .ErrorMessage(JsonPlaceholderUnavailable);
    }
}
